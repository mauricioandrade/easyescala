import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { page } from "@/test/fixtures/admin";
import { companySummary } from "@/test/fixtures/platform";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { PlatformCompanyListView } from "./PlatformCompanyListView";

function captureQueries() {
  const queries: URLSearchParams[] = [];
  server.use(http.get("*/api/v1/platform/companies", ({ request }) => {
    queries.push(new URL(request.url).searchParams);
    return HttpResponse.json(page([companySummary()], { totalPages: 2 }));
  }));
  return queries;
}

describe("PlatformCompanyListView", () => {
  it("should show the loading state while the companies load", () => {
    server.use(http.get("*/api/v1/platform/companies", async () => {
      await delay("infinite");
      return HttpResponse.json(page([]));
    }));

    renderWithProviders(<PlatformCompanyListView />);

    expect(screen.getByRole("status")).toHaveTextContent("Carregando");
  });

  it("should list the companies with plan, limit, trial end and invitation", async () => {
    renderWithProviders(<PlatformCompanyListView />);

    const link = await screen.findByRole("link", { name: "Posto Itobi" });
    expect(link).toHaveAttribute("href", "/plataforma/empresas/c-10");
    expect(screen.getByText("12.345.678/0001-95")).toBeVisible();
    expect(screen.getByText("8 de 25")).toBeVisible();
    expect(screen.getByText("20/01/2027")).toBeVisible();
    expect(screen.getByText("Pendente")).toBeVisible();
  });

  it("should invite to register the first company when there are none", async () => {
    server.use(http.get("*/api/v1/platform/companies", () => HttpResponse.json(page([]))));

    renderWithProviders(<PlatformCompanyListView />);

    expect(await screen.findByRole("link", { name: "Cadastrar a primeira empresa" }))
      .toHaveAttribute("href", "/plataforma/empresas/nova");
  });

  it("should say nothing matched when a filter returns no company", async () => {
    server.use(http.get("*/api/v1/platform/companies", () => HttpResponse.json(page([]))));

    renderWithProviders(<PlatformCompanyListView />, "/plataforma?status=SUSPENDED");

    expect(await screen.findByText("Nenhuma empresa encontrada com esse filtro.")).toBeVisible();
  });

  it("should show the error state with retry when loading fails", async () => {
    server.use(http.get("*/api/v1/platform/companies", () => new HttpResponse(null, { status: 500 })));

    renderWithProviders(<PlatformCompanyListView />);

    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });

  it("should search by name and filter by status", async () => {
    const queries = captureQueries();
    renderWithProviders(<PlatformCompanyListView />);

    await userEvent.type(screen.getByLabelText("Buscar por nome ou CNPJ"), "itobi");
    await userEvent.selectOptions(screen.getByLabelText("Situação"), "Suspensa");
    await userEvent.click(screen.getByRole("button", { name: "Filtrar" }));

    await expect.poll(() => queries.at(-1)?.toString()).toBe("status=SUSPENDED&q=itobi&page=0");
  });

  it("should keep the filter when moving to the next page", async () => {
    const queries = captureQueries();
    renderWithProviders(<PlatformCompanyListView />, "/plataforma?q=itobi");

    await userEvent.click(await screen.findByRole("button", { name: "Próxima" }));

    await expect.poll(() => queries.at(-1)?.toString()).toBe("q=itobi&page=1");
  });
});
