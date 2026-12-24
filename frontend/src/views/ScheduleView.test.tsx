import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { gridCell, gridRow, scheduleGrid, shortRest } from "@/test/fixtures/scheduleGrid";
import { departmentOption } from "@/test/fixtures/structure";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { ScheduleView } from "./ScheduleView";

const SCHEDULE_URL = "*/api/v1/schedules/:departmentId/:month";

function renderSchedule(grid?: Partial<ScheduleGrid>) {
  if (grid) server.use(http.get(SCHEDULE_URL, () => HttpResponse.json(scheduleGrid(grid))));
  renderWithProviders(<ScheduleView />, "/escala?mes=2027-02");
  return screen.findByRole("grid", { name: "Escala de Pista, fevereiro de 2027" });
}

describe("ScheduleView", () => {
  it("should show days, totals and coverage of the month", async () => {
    const grid = within(await renderSchedule());

    expect(grid.getByRole("columnheader", { name: "terça-feira, 9 de fevereiro, feriado: Aniversário da cidade" }))
      .toBeVisible();
    expect(grid.getByRole("gridcell", { name: "segunda-feira, 8 de fevereiro: Manhã, 05:00–13:00, café 09:00" }))
      .toHaveTextContent("M");
    expect(grid.getByRole("gridcell", { name: "35 h" })).toBeVisible();
    expect(grid.getByRole("gridcell", { name: /1, mínimo 2, abaixo do mínimo, só 0 trabalhando no café das 09:00/ }))
      .toBeVisible();
  });

  it("should tell why a day is locked", async () => {
    const cells = [gridCell({ kind: null, locked: "BEFORE_ADMISSION" })];
    const grid = within(await renderSchedule({ rows: [gridRow({ cells })] }));

    expect(grid.getByRole("gridcell", { name: /6 de fevereiro: Antes da admissão/ })).toBeVisible();
  });

  it("should explain a legal warning and mark its days", async () => {
    const grid = within(await renderSchedule());

    const panel = within(screen.getByRole("region", { name: "Problemas da escala" }));
    expect(panel.getByText("1 aviso grave")).toBeVisible();
    expect(panel.getByText("Lei: 11 h de descanso entre jornadas (CLT art. 66).")).toBeVisible();
    expect(panel.getByText("Ana: 9 h (sáb 21:00 → dom 06:00)")).toBeVisible();
    expect(panel.getByText(/Não são um parecer jurídico/)).toBeVisible();
    expect(grid.getAllByRole("gridcell", { name: /1 problema$/ })).toHaveLength(2);
  });

  it("should keep known warnings collapsed", async () => {
    await renderSchedule({ violations: [shortRest({ known: true })] });

    expect(screen.getByText("Nenhum problema encontrado.")).toBeVisible();
    expect(screen.getByText("Ana: 9 h (sáb 21:00 → dom 06:00)")).not.toBeVisible();
    await userEvent.click(screen.getByText("Avisos conhecidos (1)"));
    expect(screen.getByText("Ana: 9 h (sáb 21:00 → dom 06:00)")).toBeVisible();
  });

  it("should show a published schedule as read-only", async () => {
    const publishedBy = { id: "u-1", name: "Carla Dona" };
    await renderSchedule({ status: "PUBLISHED", publishedAt: "2027-01-20T12:00:00Z", publishedBy });

    expect(screen.getByText(/^Publicada em .+ por Carla Dona\. Não pode mais ser alterada\.$/)).toBeVisible();
  });

  it("should generate the draft when the month has none", async () => {
    server.use(http.get(SCHEDULE_URL, () => problem(404, "schedule-not-generated", "Ainda não foi gerada.")));
    renderWithProviders(<ScheduleView />, "/escala?mes=2027-02");

    await userEvent.click(await screen.findByRole("button", { name: "Gerar rascunho" }));

    expect(await screen.findByRole("grid")).toBeVisible();
  });

  it("should ask for the department and move between months", async () => {
    server.use(http.get("*/api/v1/departments", () =>
      HttpResponse.json([departmentOption(), departmentOption({ id: "d-2", name: "Caixa" })])));
    renderWithProviders(<ScheduleView />, "/escala?mes=2026-12");

    expect(await screen.findByText("Escolha o setor para ver a escala.")).toBeVisible();
    await userEvent.click(screen.getByRole("button", { name: "Próximo mês" }));
    expect(screen.getByText("janeiro de 2027")).toBeVisible();
    await userEvent.selectOptions(screen.getByLabelText("Setor"), "d-2");

    expect(await screen.findByRole("grid")).toBeVisible();
  });

  it("should show the empty and error states", async () => {
    server.use(http.get(SCHEDULE_URL, () => HttpResponse.json(scheduleGrid({ rows: [] })), { once: true }));
    const { unmount } = renderWithProviders(<ScheduleView />, "/escala?mes=2027-02");
    expect(await screen.findByText(/Ninguém está neste setor/)).toBeVisible();
    unmount();

    server.use(http.get(SCHEDULE_URL, () => new HttpResponse(null, { status: 500 })));
    renderWithProviders(<ScheduleView />, "/escala?mes=2027-02");
    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });
});
