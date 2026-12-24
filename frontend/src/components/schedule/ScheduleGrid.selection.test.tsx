import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { scheduleGrid } from "@/test/fixtures/scheduleGrid";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { MonthSchedule } from "./MonthSchedule";

const FIRST_DAY = /^sábado, 6 .*: Manhã/;

async function renderGrid() {
  server.use(http.get("*/api/v1/schedules/d-1/2027-02",
    () => HttpResponse.json(scheduleGrid(), { headers: { ETag: '"4"' } })));
  renderWithProviders(<MonthSchedule departmentId="d-1" month="2027-02" />);
  return within(await screen.findByRole("grid"));
}

describe("ScheduleGrid selection", () => {
  it("should select several days by touch, without Shift", async () => {
    const grid = await renderGrid();
    await userEvent.click(grid.getByRole("gridcell", { name: FIRST_DAY }));

    await userEvent.click(screen.getByRole("button", { name: "Selecionar vários", pressed: false }));
    await userEvent.click(grid.getByRole("gridcell", { name: /^segunda-feira, 8 .*: Manhã/ }));
    expect(screen.getByText("Seleção: 3 dias")).toBeVisible();
    await userEvent.click(screen.getByRole("button", { name: "Limpar seleção" }));
    await userEvent.click(grid.getByRole("gridcell", { name: /^domingo, 7 .*: Manhã/ }));

    expect(screen.getByText("Seleção: 1 dia")).toBeVisible();
  });

  it("should start a new selection after changing the days", async () => {
    const grid = await renderGrid();
    await userEvent.click(grid.getByRole("gridcell", { name: FIRST_DAY }));
    await userEvent.click(screen.getByRole("button", { name: "Selecionar vários" }));
    await userEvent.click(grid.getByRole("gridcell", { name: /^domingo, 7 .*: Manhã/ }));

    await userEvent.click(screen.getByRole("button", { name: "Alterar" }));
    expect(await screen.findByRole("dialog")).toBeVisible();
    await userEvent.keyboard("{Escape}");

    expect(await screen.findByRole("button", { name: "Selecionar vários", pressed: false })).toBeVisible();
    expect(screen.getByText("Seleção: 2 dias")).toBeVisible();
  });

  it("should clear the selection with Escape", async () => {
    const grid = await renderGrid();
    await userEvent.click(grid.getByRole("gridcell", { name: FIRST_DAY }));

    await userEvent.keyboard("{Escape}");

    expect(screen.queryByText(/^Seleção/)).not.toBeInTheDocument();
  });
});
