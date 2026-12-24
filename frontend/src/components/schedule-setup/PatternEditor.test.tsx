import { screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http } from "msw";
import { describe, expect, it, vi } from "vitest";
import { schedulePattern, shift } from "@/test/fixtures/schedule";
import { captureRequests } from "@/test/mocks/capture";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import type { SchedulePattern } from "@/types/schedule";
import { PatternEditor } from "./PatternEditor";

const SHIFTS = [shift(), shift({ id: "s-2", code: "T", name: "Tarde" })];

function renderEditor(pattern?: SchedulePattern) {
  const onDone = vi.fn();
  renderWithProviders(<PatternEditor pattern={pattern} shifts={SHIFTS} onDone={onDone} />);
  return onDone;
}

function save() {
  return userEvent.click(screen.getByRole("button", { name: "Salvar" }));
}

describe("PatternEditor", () => {
  it("should create a two-day cycle when starting from the 12x36 template", async () => {
    const calls = captureRequests("post", "*/api/v1/schedule-patterns", schedulePattern());
    const onDone = renderEditor();
    await screen.findByRole("option", { name: "12x36" });

    await userEvent.selectOptions(screen.getByLabelText("Modelo"), "12x36");
    await userEvent.selectOptions(screen.getByLabelText("Turno do modelo"), "s-2");
    await userEvent.click(screen.getByRole("button", { name: "Usar modelo" }));
    expect(screen.getByRole("status")).toHaveTextContent("Ciclo: 2 dias");
    await save();

    await waitFor(() => expect(onDone).toHaveBeenCalled());
    expect(calls[0]?.body).toEqual({ name: "12x36", twelveByThirtySix: true, positions: ["s-2", null] });
  });

  it("should warn about the collective agreement only for templates that need one", async () => {
    renderEditor();
    await screen.findByRole("option", { name: "24x48" });

    await userEvent.selectOptions(screen.getByLabelText("Modelo"), "24x48");
    expect(screen.getByText(/só é aceita com acordo ou convenção coletiva/)).toBeVisible();
    await userEvent.selectOptions(screen.getByLabelText("Modelo"), "12x36");

    expect(screen.queryByText(/convenção coletiva/)).not.toBeInTheDocument();
  });

  it("should change and remove days of an existing pattern", async () => {
    const calls = captureRequests("put", "*/api/v1/schedule-patterns/p-1", schedulePattern());
    renderEditor(schedulePattern());

    await userEvent.selectOptions(screen.getByLabelText("Dia 1"), "s-2");
    await userEvent.click(screen.getByRole("button", { name: "Remover dia 2" }));
    await save();

    await waitFor(() => expect(calls).toHaveLength(1));
    expect(calls[0]?.body).toMatchObject({ positions: ["s-2", null] });
    expect(calls[0]?.ifMatch).toBe('"2"');
    expect(screen.getByRole("status")).toHaveTextContent("Ciclo: 2 dias");
  });

  it("should add and remove days using only the keyboard", async () => {
    renderEditor();

    screen.getByRole("button", { name: "Adicionar dia" }).focus();
    await userEvent.keyboard("{Enter}");
    expect(await screen.findByLabelText("Dia 1")).toHaveFocus();
    await userEvent.tab();
    await userEvent.keyboard("{Enter}");

    expect(screen.queryByLabelText("Dia 1")).not.toBeInTheDocument();
    expect(screen.getByRole("list", { name: "Dias do ciclo" })).toHaveFocus();
  });

  it("should explain when a pattern in use cannot change its length", async () => {
    server.use(http.put("*/api/v1/schedule-patterns/:id", () =>
      problem(422, "pattern-length-locked", "Este padrão já foi atribuído e não pode mudar de tamanho.")));
    const onDone = renderEditor(schedulePattern());

    await userEvent.click(screen.getByRole("button", { name: "Adicionar dia" }));
    await save();

    expect(await screen.findByRole("alert")).toHaveTextContent("não pode mudar de tamanho");
    expect(onDone).not.toHaveBeenCalled();
  });

  it("should show a repeated name next to the field", async () => {
    server.use(http.put("*/api/v1/schedule-patterns/:id", () =>
      problem(409, "pattern-name-taken", "Já existe um padrão com este nome.")));
    renderEditor(schedulePattern());

    await save();

    expect(await screen.findByText("Já existe um padrão com este nome.")).toBeVisible();
    expect(screen.getByLabelText("Nome")).toHaveAttribute("aria-invalid", "true");
  });

  it("should require a name and at least one day", async () => {
    renderEditor();

    await save();

    expect(await screen.findByText("Informe o nome.")).toBeVisible();
    expect(screen.getByRole("alert")).toHaveTextContent("O ciclo precisa ter pelo menos 1 dia.");
  });
});
