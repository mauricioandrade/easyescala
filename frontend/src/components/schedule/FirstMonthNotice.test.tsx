import { screen } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { scheduleGrid } from "@/test/fixtures/scheduleGrid";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { ScheduleView } from "@/views/ScheduleView";

const NOTICE = "Não há escala de janeiro de 2027 neste setor. Descanso, dias seguidos e domingos foram conferidos só "
  + "com os dias deste mês.";

async function renderSchedule(grid: Partial<ScheduleGrid>) {
  server.use(http.get("*/api/v1/schedules/:departmentId/:month", () => HttpResponse.json(scheduleGrid(grid))));
  renderWithProviders(<ScheduleView />, "/escala?mes=2027-02");
  await screen.findByRole("region", { name: "Problemas da escala" });
}

describe("FirstMonthNotice", () => {
  it("should show next to the problems when the previous month has no schedule", async () => {
    await renderSchedule({ previousMonthScheduled: false });

    expect(screen.getByText(NOTICE)).toBeVisible();
    expect(screen.getByText("1 aviso grave")).toBeVisible();
  });

  it("should show when the first month has no problems", async () => {
    await renderSchedule({ previousMonthScheduled: false, violations: [] });

    expect(screen.getByText(NOTICE)).toBeVisible();
    expect(screen.getByText("Nenhum problema encontrado.")).toBeVisible();
  });

  it("should not show when the previous month has a schedule", async () => {
    await renderSchedule({ previousMonthScheduled: true });

    expect(screen.queryByText(/Não há escala de/)).not.toBeInTheDocument();
  });
});
