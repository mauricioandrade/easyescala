import { screen, within } from "@testing-library/react";
import { delay, http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { employeeDetail } from "@/test/fixtures/employee";
import { renderDetail } from "@/test/employeeDetail";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";

const PENDING_DEPARTMENT = { id: "d-2", name: "Caixa", establishmentId: "e-1", establishmentName: "Posto Centro" };

describe("EmployeeDetailView states", () => {
  it("should show the loading state", () => {
    renderDetail();
    server.use(http.get("*/api/v1/employees/emp-1", async () => {
      await delay("infinite");
      return HttpResponse.json(employeeDetail());
    }));

    expect(screen.getByRole("status")).toHaveTextContent("Carregando");
  });

  it("should show the error with a retry option", async () => {
    renderDetail();
    server.use(http.get("*/api/v1/employees/emp-1", () => problem(404, "not-found", "Não encontrado.")));

    expect(await screen.findByText("Não foi possível carregar")).toBeVisible();
  });

  it("should show data, history and the available actions of an active employee", async () => {
    renderDetail({ email: "joao@posto.com" });

    expect(await screen.findByRole("heading", { name: "João Frentista" })).toBeVisible();
    expect(screen.getByText("529.982.247-25")).toBeVisible();
    const history = screen.getByRole("region", { name: "Histórico" });
    expect(within(history).getByText(/Posto Centro · Pista, desde 05\/01\/2026/)).toBeVisible();
    expect(screen.getByRole("link", { name: "Editar dados" })).toHaveAttribute("href", "/funcionarios/emp-1/editar");
    expect(screen.getByRole("button", { name: "Transferir" })).toBeVisible();
    expect(screen.getByRole("button", { name: "Desligar" })).toBeVisible();
    expect(screen.queryByRole("button", { name: "Readmitir" })).not.toBeInTheDocument();
  });

  it("should offer to cancel a scheduled dismissal", async () => {
    renderDetail({ scheduledDismissalDate: "2027-01-31" });

    expect(await screen.findByText("Desligamento em 31/01/2027")).toBeVisible();
    expect(screen.getByRole("button", { name: "Cancelar desligamento" })).toBeVisible();
    expect(screen.queryByRole("button", { name: "Desligar" })).not.toBeInTheDocument();
  });

  it("should only offer readmission to a dismissed employee", async () => {
    renderDetail({ status: "DISMISSED", history: { assignments: [], employments: [
      { admissionDate: "2025-01-05", dismissalDate: "2026-06-30" }] } });

    expect(await screen.findByRole("button", { name: "Readmitir" })).toBeVisible();
    expect(screen.queryByRole("button", { name: "Transferir" })).not.toBeInTheDocument();
    expect(screen.getByText(/desligamento em 30\/06\/2026/)).toBeVisible();
  });

  it("should show future admission and pending transfer", async () => {
    renderDetail({ status: "FUTURE_ADMISSION",
      pendingTransfer: { id: "a-2", department: PENDING_DEPARTMENT, startDate: "2027-02-01" } });

    expect(await screen.findByText("Admissão futura")).toBeVisible();
    expect(screen.getByText(/Transferência para Posto Centro · Caixa em 01\/02\/2027/)).toBeVisible();
    expect(screen.getByRole("button", { name: "Cancelar transferência" })).toBeVisible();
  });

  it("should hide every action from the manager of the destination department", async () => {
    renderDetail({ readOnly: true, email: "joao@posto.com",
      pendingTransfer: { id: "a-2", department: PENDING_DEPARTMENT, startDate: "2027-02-01" } });

    expect(await screen.findByText(/Transferência para o seu setor em 01\/02\/2027/)).toBeVisible();
    expect(screen.queryByRole("button")).not.toBeInTheDocument();
    expect(screen.queryByRole("link", { name: "Editar dados" })).not.toBeInTheDocument();
  });
});
