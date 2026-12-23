import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { shift } from "@/test/fixtures/schedule";
import { captureRequests } from "@/test/mocks/capture";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { ScheduleSetupView } from "./ScheduleSetupView";

async function openNewShiftDialog() {
  renderWithProviders(<ScheduleSetupView />);
  await screen.findByRole("table", { name: "Turnos" });
  await userEvent.click(screen.getByRole("button", { name: "Novo turno" }));
  return screen.getByRole("dialog");
}

async function fillShift(dialog: HTMLElement) {
  const form = within(dialog);
  await userEvent.type(form.getByLabelText("Código"), "t");
  await userEvent.type(form.getByLabelText("Nome"), "Tarde");
  await userEvent.type(form.getByLabelText("Início"), "13:00");
  await userEvent.type(form.getByLabelText("Fim"), "21:00");
  await userEvent.type(form.getByLabelText(/Horários do café/), "17:00, 17:15");
}

describe("ScheduleSetupView shifts", () => {
  it("should list shifts with their hours and café slots", async () => {
    renderWithProviders(<ScheduleSetupView />);

    const table = await screen.findByRole("table", { name: "Turnos" });
    expect(within(table).getByText("05:00–13:00")).toBeVisible();
    expect(within(table).getByText("09:00, 09:15")).toBeVisible();
  });

  it("should create a shift with café slots", async () => {
    const calls = captureRequests("post", "*/api/v1/shifts", shift({ code: "T" }));
    const dialog = await openNewShiftDialog();

    await fillShift(dialog);
    await userEvent.click(within(dialog).getByRole("button", { name: "Salvar" }));

    await waitFor(() => expect(calls).toHaveLength(1));
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
    expect(calls[0]?.body).toMatchObject({ code: "T", breakMinutes: 60, breakSlots: ["17:00", "17:15"],
      sundayStart: null });
  });

  it("should show a repeated code next to the field", async () => {
    server.use(http.post("*/api/v1/shifts", () =>
      problem(409, "shift-code-taken", "Já existe um turno ativo com este código.")));
    const dialog = await openNewShiftDialog();

    await fillShift(dialog);
    await userEvent.click(within(dialog).getByRole("button", { name: "Salvar" }));

    expect(await within(dialog).findByText("Já existe um turno ativo com este código.")).toBeVisible();
    expect(within(dialog).getByLabelText("Código")).toHaveAttribute("aria-invalid", "true");
  });

  it("should archive a shift", async () => {
    const calls = captureRequests("post", "*/api/v1/shifts/:id/archive", shift({ archived: true }));
    renderWithProviders(<ScheduleSetupView />);

    await userEvent.click(await screen.findByRole("button", { name: "Arquivar turno M" }));

    await waitFor(() => expect(calls).toHaveLength(1));
  });

  it("should show the loading, empty and error states", async () => {
    server.use(http.get("*/api/v1/shifts", async () => {
      await delay("infinite");
      return HttpResponse.json([]);
    }));
    const { unmount } = renderWithProviders(<ScheduleSetupView />);
    expect(screen.getByRole("status")).toHaveTextContent("Carregando");
    unmount();

    server.use(http.get("*/api/v1/shifts", () => HttpResponse.json([])));
    const empty = renderWithProviders(<ScheduleSetupView />);
    expect(await screen.findByText(/Nenhum turno cadastrado/)).toBeVisible();
    empty.unmount();

    server.use(http.get("*/api/v1/shifts", () => new HttpResponse(null, { status: 500 })));
    renderWithProviders(<ScheduleSetupView />);
    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });
});

describe("ScheduleSetupView settings", () => {
  it("should save the week start and commerce with the current version", async () => {
    const calls = captureRequests("put", "*/api/v1/schedule-settings", { weekStart: "SATURDAY", commerce: true });
    renderWithProviders(<ScheduleSetupView />);
    await userEvent.click(screen.getByRole("tab", { name: "Geral" }));

    await userEvent.selectOptions(await screen.findByLabelText("A semana da escala começa em"), "SATURDAY");
    await userEvent.click(screen.getByLabelText("A empresa é de comércio"));
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    await waitFor(() => expect(calls).toHaveLength(1));
    expect(calls[0]?.body).toEqual({ weekStart: "SATURDAY", commerce: true });
    expect(calls[0]?.ifMatch).toBe('"0"');
  });
});
