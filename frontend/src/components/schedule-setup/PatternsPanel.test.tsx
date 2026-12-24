import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { schedulePattern } from "@/test/fixtures/schedule";
import { captureRequests } from "@/test/mocks/capture";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { PatternsPanel } from "./PatternsPanel";

describe("PatternsPanel", () => {
  it("should list patterns with their cycle", async () => {
    renderWithProviders(<PatternsPanel />);

    const table = await screen.findByRole("table", { name: "Padrões de escala" });

    expect(within(table).getByText("3 dias")).toBeVisible();
    expect(within(table).getByText("M M F")).toBeVisible();
  });

  it("should close the dialog after saving a pattern", async () => {
    renderWithProviders(<PatternsPanel />);
    await userEvent.click(await screen.findByRole("button", { name: "Editar padrão Frentistas" }));

    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
  });

  it("should archive a pattern", async () => {
    const calls = captureRequests("post", "*/api/v1/schedule-patterns/p-1/archive",
      schedulePattern({ archived: true }));
    renderWithProviders(<PatternsPanel />);

    await userEvent.click(await screen.findByRole("button", { name: "Arquivar padrão Frentistas" }));

    await waitFor(() => expect(calls).toHaveLength(1));
  });

  it("should reactivate an archived pattern", async () => {
    server.use(http.get("*/api/v1/schedule-patterns", () => HttpResponse.json([schedulePattern({ archived: true })])));
    const calls = captureRequests("post", "*/api/v1/schedule-patterns/p-1/reactivate", schedulePattern());
    renderWithProviders(<PatternsPanel />);

    await userEvent.click(await screen.findByLabelText("Mostrar arquivados"));
    await userEvent.click(await screen.findByRole("button", { name: "Reativar padrão Frentistas" }));

    await waitFor(() => expect(calls).toHaveLength(1));
  });

  it("should show the empty and error states", async () => {
    server.use(http.get("*/api/v1/schedule-patterns", () => HttpResponse.json([])));
    const { unmount } = renderWithProviders(<PatternsPanel />);
    expect(await screen.findByText(/Nenhum padrão cadastrado/)).toBeVisible();
    unmount();

    server.use(http.get("*/api/v1/schedule-patterns", () => new HttpResponse(null, { status: 500 })));
    renderWithProviders(<PatternsPanel />);
    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });
});
