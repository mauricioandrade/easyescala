import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { scheduleGrid, shortRest } from "@/test/fixtures/scheduleGrid";
import { captureRequests } from "@/test/mocks/capture";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import type { Violation } from "@/types/scheduleGrid";
import { MonthSchedule } from "./MonthSchedule";

const SCHEDULE_URL = "*/api/v1/schedules/d-1/2027-02";
const PUBLISH_URL = `${SCHEDULE_URL}/publish`;

async function openDialog(violations: Violation[]) {
  server.use(http.get(SCHEDULE_URL, () =>
    HttpResponse.json(scheduleGrid({ violations }), { headers: { ETag: '"4"' } })));
  renderWithProviders(<MonthSchedule departmentId="d-1" month="2027-02" />);
  await userEvent.click(await screen.findByRole("button", { name: "Publicar" }));
  return within(screen.getByRole("dialog"));
}

function refuse(status: number, type: string, violations: Violation[]) {
  server.use(http.post(PUBLISH_URL, () => HttpResponse.json(
    { type: `https://easyescala.com.br/problems/${type}`, status, detail: "Recusado.", violations }, { status })));
}

describe("PublishDialog", () => {
  it("should publish after confirming the legal warnings", async () => {
    const calls = captureRequests("post", PUBLISH_URL,
      scheduleGrid({ status: "PUBLISHED", publishedAt: "2027-01-20T12:00:00Z" }));
    const dialog = await openDialog([shortRest(), shortRest({ key: "k-2", known: true })]);

    expect(dialog.getByText(/publicar com 1 aviso grave\./)).toBeVisible();
    expect(dialog.getByText("Ana: 9 h (sáb 21:00 → dom 06:00)")).toBeVisible();
    expect(dialog.queryByRole("button", { name: /^Ana: 9 h/ })).not.toBeInTheDocument();
    await userEvent.click(dialog.getByRole("button", { name: "Publicar mesmo assim" }));

    expect(await screen.findByText("Publicada")).toBeVisible();
    expect(screen.queryByRole("button", { name: "Alterar" })).not.toBeInTheDocument();
    expect(calls[0]).toMatchObject({ ifMatch: '"4"', body: { acknowledged: ["k-1"] } });
  });

  it("should publish directly when there is nothing to confirm", async () => {
    const calls = captureRequests("post", PUBLISH_URL, scheduleGrid({ status: "PUBLISHED" }));
    const dialog = await openDialog([]);

    await userEvent.click(dialog.getByRole("button", { name: "Publicar escala" }));

    await waitFor(() => expect(calls[0]?.body).toEqual({ acknowledged: [] }));
  });

  it("should ask again with the new warnings the server found", async () => {
    refuse(409, "warnings-not-acknowledged", [shortRest({ key: "k-9", dates: ["2027-02-08", "2027-02-09"] })]);
    const dialog = await openDialog([shortRest()]);

    await userEvent.click(dialog.getByRole("button", { name: "Publicar mesmo assim" }));
    expect(await dialog.findByText(/Apareceram avisos novos/)).toBeVisible();
    expect(dialog.getByText(/publicar com 2 avisos graves\./)).toBeVisible();
    const calls = captureRequests("post", PUBLISH_URL, scheduleGrid({ status: "PUBLISHED" }));
    await userEvent.click(dialog.getByRole("button", { name: "Publicar mesmo assim" }));

    await waitFor(() => expect(calls[0]?.body).toEqual({ acknowledged: ["k-1", "k-9"] }));
  });

  it("should tell what is impossible when the server refuses", async () => {
    refuse(422, "blocking-violation", [shortRest({ code: "WORK_ON_ABSENCE", severity: "BLOCKING",
      facts: { absence: "VACATION" }, dates: ["2027-02-06"], legalSource: null })]);
    const dialog = await openDialog([]);

    await userEvent.click(dialog.getByRole("button", { name: "Publicar escala" }));

    expect(await dialog.findByText("Ana: Férias em 06/02")).toBeVisible();
  });
});
