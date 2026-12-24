import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { gridCell, gridRow, scheduleGrid, shortRest } from "@/test/fixtures/scheduleGrid";
import { captureRequests } from "@/test/mocks/capture";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { MonthSchedule } from "./MonthSchedule";

const FIRST_DAY = /^sábado, 6 .*: Manhã/;
const SCHEDULE_URL = "*/api/v1/schedules/d-1/2027-02";

async function renderGrid(overrides: Partial<ScheduleGrid> = {}) {
  server.use(http.get(SCHEDULE_URL, () => HttpResponse.json(scheduleGrid(overrides), { headers: { ETag: '"4"' } })));
  renderWithProviders(<MonthSchedule departmentId="d-1" month="2027-02" />);
  return within(await screen.findByRole("grid"));
}

async function openPicker() {
  await userEvent.keyboard("{Enter}");
  return within(await screen.findByRole("dialog"));
}

describe("ScheduleGrid editing", () => {
  it("should give a day off to three days with the keyboard", async () => {
    const calls = captureRequests("patch", `${SCHEDULE_URL}/days`, scheduleGrid({ violations: [] }));
    const grid = await renderGrid();

    await userEvent.click(grid.getByRole("gridcell", { name: FIRST_DAY }));
    await userEvent.keyboard("{Shift>}{ArrowRight}{ArrowRight}{/Shift}");
    expect(screen.getByText("Seleção: 3 dias")).toBeVisible();
    await userEvent.click((await openPicker()).getByRole("button", { name: "Folga" }));

    expect(await screen.findByText("Nenhum problema encontrado.")).toBeVisible();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(calls[0]).toMatchObject({ ifMatch: '"4"', body: { changes: ["2027-02-06", "2027-02-07", "2027-02-08"].map((date) => (
      { employeeId: "emp-1", date, kind: "REST", shiftId: null, breakStart: null })) } });
  });

  it("should tell why a shift on a vacation day was refused", async () => {
    const violation = shortRest({ code: "WORK_ON_ABSENCE", severity: "BLOCKING", dates: ["2027-02-06"],
      facts: { absence: "VACATION" }, legalSource: null });
    server.use(http.patch(`${SCHEDULE_URL}/days`, () => HttpResponse.json(
      { type: "https://easyescala.com.br/problems/blocking-violation", status: 422, detail: "Nada foi salvo.",
        violations: [violation] }, { status: 422 })));
    const grid = await renderGrid();

    await userEvent.click(grid.getByRole("gridcell", { name: FIRST_DAY }));
    const picker = await openPicker();
    await userEvent.click(picker.getByRole("button", { name: "T · Tarde" }));

    expect(await picker.findByText("Nada foi salvo.")).toBeVisible();
    expect(picker.getByText("Ana: Férias em 06/02")).toBeVisible();
  });

  it("should change only the break", async () => {
    const calls = captureRequests("patch", `${SCHEDULE_URL}/days`, scheduleGrid());
    const grid = await renderGrid();

    await userEvent.click(grid.getByRole("gridcell", { name: FIRST_DAY }));
    await userEvent.click(await (await openPicker()).findByRole("button", { name: "09:15" }));

    await waitFor(() => expect(calls[0]?.body).toMatchObject(
      { changes: [{ kind: "WORK", shiftId: "s-1", breakStart: "09:15" }] }));
  });

  it("should offer to reload when someone else changed the schedule", async () => {
    server.use(http.patch(`${SCHEDULE_URL}/days`, () => problem(412, "stale-version", "Mudou.")));
    const grid = await renderGrid();
    await userEvent.click(grid.getByRole("gridcell", { name: FIRST_DAY }));
    const picker = await openPicker();
    await userEvent.click(picker.getByRole("button", { name: "Folga" }));
    await userEvent.click(await picker.findByRole("button", { name: "Recarregar escala" }));

    expect(picker.queryByRole("alert")).not.toBeInTheDocument();
  });

  it("should not change a locked day", async () => {
    const cells = [gridCell({ kind: null, shiftId: null, locked: "DISMISSED" })];
    const grid = await renderGrid({ rows: [gridRow({ cells })] });

    await userEvent.click(grid.getByRole("gridcell", { name: /Desligado/ }));

    const picker = await openPicker();
    expect(picker.getByText("Dia travado")).toBeVisible();
    expect(picker.queryByRole("group", { name: "Turnos" })).not.toBeInTheDocument();
  });

  it("should clear the selection with Escape", async () => {
    const grid = await renderGrid();
    await userEvent.click(grid.getByRole("gridcell", { name: FIRST_DAY }));

    await userEvent.keyboard("{Escape}");

    expect(screen.queryByText(/^Seleção/)).not.toBeInTheDocument();
  });
});
