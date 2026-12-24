import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { afterEach, beforeEach, describe, expect, it, vi } from "vitest";
import { page } from "@/test/fixtures/admin";
import { holiday } from "@/test/fixtures/schedule";
import { establishment } from "@/test/fixtures/structure";
import { captureRequests } from "@/test/mocks/capture";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { HolidaysPanel } from "./HolidaysPanel";

async function submitHoliday() {
  await userEvent.click(await screen.findByRole("button", { name: "Novo feriado" }));
  const dialog = within(screen.getByRole("dialog"));
  await userEvent.type(dialog.getByLabelText("Data"), "2026-07-16");
  await userEvent.type(dialog.getByLabelText("Nome"), "Nossa Senhora do Carmo");
  await userEvent.click(dialog.getByRole("button", { name: "Salvar" }));
}

describe("HolidayList", () => {
  beforeEach(() => {
    vi.useFakeTimers({ toFake: ["Date"] });
    vi.setSystemTime(new Date("2026-06-10T12:00:00Z"));
  });

  afterEach(() => vi.useRealTimers());

  it("should list national and local holidays and remove only the local ones", async () => {
    renderWithProviders(<HolidaysPanel />);

    const table = within(await screen.findByRole("table", { name: "Feriados" }));

    expect(table.getByText("25/12/2026")).toBeVisible();
    expect(table.getByText("Municipal")).toBeVisible();
    expect(table.getAllByRole("button")).toHaveLength(1);
  });

  it("should load the holidays of the chosen unit and year", async () => {
    server.use(http.get("*/api/v1/establishments", () =>
      HttpResponse.json(page([establishment(), establishment({ id: "e-2", name: "Filial" })]))));
    const calls = captureRequests("get", "*/api/v1/holidays", []);
    renderWithProviders(<HolidaysPanel />);

    await userEvent.selectOptions(await screen.findByLabelText("Unidade"), "e-2");
    await userEvent.selectOptions(screen.getByLabelText("Ano"), "2027");

    expect(await screen.findByText("Nenhum feriado neste ano.")).toBeVisible();
    expect(calls.at(-1)?.url.searchParams.toString()).toBe("establishmentId=e-2&year=2027");
  });

  it("should create a municipal holiday in the selected unit", async () => {
    const calls = captureRequests("post", "*/api/v1/holidays", holiday());
    renderWithProviders(<HolidaysPanel />);

    await submitHoliday();

    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(calls[0]?.body).toEqual({ establishmentId: "e-1", date: "2026-07-16", name: "Nossa Senhora do Carmo",
      scope: "MUNICIPAL" });
  });

  it("should show a repeated date next to the field", async () => {
    server.use(http.post("*/api/v1/holidays", () =>
      problem(409, "holiday-exists", "Esta unidade já tem um feriado nesta data.")));
    renderWithProviders(<HolidaysPanel />);

    await submitHoliday();

    expect(await screen.findByText("Esta unidade já tem um feriado nesta data.")).toBeVisible();
    expect(screen.getByLabelText("Data")).toHaveAttribute("aria-invalid", "true");
  });

  it("should remove a local holiday after confirmation", async () => {
    const calls = captureRequests("delete", "*/api/v1/holidays/h-1");
    renderWithProviders(<HolidaysPanel />);

    await userEvent.click(await screen.findByRole("button", { name: "Remover feriado Nossa Senhora do Carmo" }));
    await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Remover" }));

    await waitFor(() => expect(calls).toHaveLength(1));
    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
  });
});
