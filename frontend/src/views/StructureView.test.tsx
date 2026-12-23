import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { page } from "@/test/fixtures/admin";
import { department, establishment } from "@/test/fixtures/structure";
import { captureRequests } from "@/test/mocks/capture";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { StructureView } from "./StructureView";

function listEstablishments(...items: ReturnType<typeof establishment>[]) {
  server.use(http.get("*/api/v1/establishments", () => HttpResponse.json(page(items))));
}

describe("StructureView states", () => {
  it("should show the loading state", () => {
    server.use(http.get("*/api/v1/establishments", async () => {
      await delay("infinite");
      return HttpResponse.json(page([]));
    }));

    renderWithProviders(<StructureView />);

    expect(screen.getByRole("status")).toHaveTextContent("Carregando");
  });

  it("should list establishments with their departments", async () => {
    listEstablishments(establishment({ departments: [department(), department({ id: "d-2", name: "Caixa" })] }));

    renderWithProviders(<StructureView />);

    const list = await screen.findByRole("list", { name: "Setores de Posto Centro" });
    expect(within(list).getAllByRole("listitem")).toHaveLength(2);
    expect(screen.getByText("Recife - PE")).toBeVisible();
  });

  it("should show the empty state", async () => {
    listEstablishments();

    renderWithProviders(<StructureView />);

    expect(await screen.findByText(/Nenhuma unidade ativa/)).toBeVisible();
  });

  it("should show the error state with retry", async () => {
    server.use(http.get("*/api/v1/establishments", () => new HttpResponse(null, { status: 500 })));

    renderWithProviders(<StructureView />);

    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });

  it("should ask for archived establishments when the tab changes", async () => {
    const calls = captureRequests("get", "*/api/v1/establishments", page([]));
    renderWithProviders(<StructureView />);

    await userEvent.click(screen.getByRole("tab", { name: "Arquivadas" }));

    expect(await screen.findByText("Nenhuma unidade arquivada.")).toBeVisible();
    expect(calls.at(-1)?.url.searchParams.get("status")).toBe("ARCHIVED");
  });
});
