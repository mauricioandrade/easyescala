import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { describe, expect, it, vi } from "vitest";
import { page } from "@/test/fixtures/admin";
import { employeeSummary } from "@/test/fixtures/employee";
import { captureRequests } from "@/test/mocks/capture";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { EmployeeListView } from "./EmployeeListView";

describe("EmployeeListView", () => {
  it("should show the loading state", () => {
    server.use(http.get("*/api/v1/employees", async () => {
      await delay("infinite");
      return HttpResponse.json(page([]));
    }));

    renderWithProviders(<EmployeeListView />);

    expect(screen.getByRole("status")).toHaveTextContent("Carregando");
  });

  it("should list employees with masked CPF, posting, status and app access", async () => {
    server.use(http.get("*/api/v1/employees", () => HttpResponse.json(page([
      employeeSummary({ status: "FUTURE_ADMISSION", appAccess: "INVITED", scheduledDismissalDate: "2027-01-31" }),
    ]))));

    renderWithProviders(<EmployeeListView />);

    const row = (await screen.findByRole("link", { name: "João Frentista" })).closest("tr") as HTMLElement;
    expect(within(row).getByText("***.456.789-**")).toBeVisible();
    expect(within(row).getByText("Posto Centro · Pista")).toBeVisible();
    expect(within(row).getByText("Admissão futura")).toBeVisible();
    expect(within(row).getByText("Desligamento em 31/01/2027")).toBeVisible();
    expect(within(row).getByText("Convidado")).toBeVisible();
  });

  it("should show the empty state", async () => {
    server.use(http.get("*/api/v1/employees", () => HttpResponse.json(page([]))));

    renderWithProviders(<EmployeeListView />);

    expect(await screen.findByText("Nenhum funcionário cadastrado ainda.")).toBeVisible();
  });

  it("should show the error state with retry", async () => {
    server.use(http.get("*/api/v1/employees", () => new HttpResponse(null, { status: 500 })));

    renderWithProviders(<EmployeeListView />);

    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });

  it("should send the search and filters in the query", async () => {
    const calls = captureRequests("get", "*/api/v1/employees", page([]));
    renderWithProviders(<EmployeeListView />);
    await screen.findByRole("option", { name: "Posto Centro · Pista" });

    await userEvent.type(screen.getByLabelText("Buscar por nome ou CPF"), "joão");
    await userEvent.selectOptions(screen.getByLabelText("Unidade"), "e-1");
    await userEvent.selectOptions(screen.getByLabelText("Setor"), "d-1");
    await userEvent.selectOptions(screen.getByLabelText("Situação"), "DISMISSED");
    await userEvent.click(screen.getByRole("button", { name: "Filtrar" }));

    expect(await screen.findByText("Nenhum funcionário encontrado com esses filtros.")).toBeVisible();
    await vi.waitFor(() => expect(calls.at(-1)?.url.searchParams.toString())
      .toBe("q=jo%C3%A3o&establishmentId=e-1&departmentId=d-1&status=DISMISSED&page=0"));
  });
});
