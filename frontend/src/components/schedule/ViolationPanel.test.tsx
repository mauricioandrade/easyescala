import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { gridRow, scheduleGrid, shortRest } from "@/test/fixtures/scheduleGrid";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { MonthSchedule } from "./MonthSchedule";

const SHORT_REST = "Ana: 9 h (sáb 21:00 → dom 06:00)";
const COVERAGE = shortRest({ key: "k-2", code: "COVERAGE", severity: "ADVISORY", employeeId: null,
  dates: ["2027-02-06"], facts: { shiftId: "s-1", required: 2, scheduled: 1 }, legalSource: null });

async function renderBoard(overrides: Partial<ScheduleGrid> = {}) {
  server.use(http.get("*/api/v1/schedules/d-1/2027-02",
    () => HttpResponse.json(scheduleGrid(overrides), { headers: { ETag: '"4"' } })));
  renderWithProviders(<MonthSchedule departmentId="d-1" month="2027-02" />);
  return within(await screen.findByRole("grid"));
}

function goTo(name: string) {
  return userEvent.click(screen.getByRole("button", { name }));
}

describe("ViolationPanel", () => {
  it("should focus and select the first day of the problem in the row of the employee", async () => {
    const rows = [gridRow({ employeeId: "emp-2", name: "Bruno" }), gridRow()];
    const grid = await renderBoard({ rows });

    await goTo(SHORT_REST);

    const ana = within(grid.getByRole("row", { name: /^Ana/ }));
    expect(ana.getByRole("gridcell", { name: /^sábado, 6 / })).toHaveFocus();
    expect(screen.getByText("Seleção: 1 dia")).toBeVisible();
  });

  it("should go by keyboard and continue with the arrows from that day", async () => {
    const grid = await renderBoard({ violations: [shortRest({ dates: ["2027-02-07", "2027-02-08"] })] });
    screen.getByRole("button", { name: SHORT_REST }).focus();

    await userEvent.keyboard("{Enter}");
    expect(grid.getByRole("gridcell", { name: /^domingo, 7 .*Manhã/ })).toHaveFocus();
    await userEvent.keyboard("{ArrowRight}");

    expect(grid.getByRole("gridcell", { name: /^segunda-feira, 8 .*Manhã/ })).toHaveFocus();
  });

  it("should focus the coverage of the shift without opening the day picker", async () => {
    const grid = await renderBoard({ violations: [COVERAGE] });

    await goTo("Manhã, 06/02: 1 de 2 pessoas");
    await userEvent.keyboard("{Enter}");

    expect(grid.getByRole("gridcell", { name: /^sábado, 6 .*: 1, mínimo 2/ })).toHaveFocus();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("should go to the first day in the grid when the problem starts in the previous month", async () => {
    const grid = await renderBoard({ violations: [shortRest({ dates: ["2027-01-31", "2027-02-07"] })] });

    await goTo(SHORT_REST);

    expect(grid.getByRole("gridcell", { name: /^domingo, 7 .*Manhã/ })).toHaveFocus();
  });

  it("should go to the day of a known warning", async () => {
    const grid = await renderBoard({ violations: [shortRest({ known: true })] });
    await userEvent.click(screen.getByText("Avisos conhecidos (1)"));

    await goTo(SHORT_REST);

    expect(grid.getByRole("gridcell", { name: /^sábado, 6 .*Manhã/ })).toHaveFocus();
  });

  it("should only focus the day when the schedule is published", async () => {
    const grid = await renderBoard({ status: "PUBLISHED", publishedAt: "2027-01-20T12:00:00Z" });

    await goTo(SHORT_REST);
    await userEvent.keyboard("{Enter}");

    expect(grid.getByRole("gridcell", { name: /^sábado, 6 .*Manhã/ })).toHaveFocus();
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(screen.queryByText(/^Seleção/)).not.toBeInTheDocument();
  });
});
