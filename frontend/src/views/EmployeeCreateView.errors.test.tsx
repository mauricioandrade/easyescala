import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { fillEmployee } from "@/test/employeeForm";
import { renderWithProviders } from "@/test/renderWithProviders";
import { EmployeeCreateView } from "./EmployeeCreateView";

async function submit() {
  await fillEmployee();
  await userEvent.click(screen.getByRole("button", { name: "Salvar" }));
}

describe("EmployeeCreateView server errors", () => {
  it("should show a repeated CPF on the CPF field", async () => {
    server.use(http.post("*/api/v1/employees", () =>
      problem(409, "cpf-already-registered", "Já existe um funcionário com este CPF.")));
    renderWithProviders(<EmployeeCreateView />);

    await submit();

    expect(await screen.findByText("Já existe um funcionário com este CPF.")).toBeVisible();
    expect(screen.getByLabelText("CPF")).toHaveAttribute("aria-invalid", "true");
  });

  it("should link to the dismissed employee that owns the CPF", async () => {
    server.use(http.post("*/api/v1/employees", () => HttpResponse.json({
      type: "https://easyescala.com.br/problems/cpf-belongs-to-dismissed-employee", status: 409,
      detail: "Este CPF é de um funcionário desligado.", employeeId: "emp-9",
    }, { status: 409, headers: { "Content-Type": "application/problem+json" } })));
    renderWithProviders(<EmployeeCreateView />);

    await submit();

    expect(await screen.findByRole("link", { name: "Abrir o cadastro do funcionário desligado" }))
      .toHaveAttribute("href", "/funcionarios/emp-9");
  });

  it("should show the plan limit as an alert", async () => {
    server.use(http.post("*/api/v1/employees", () =>
      problem(422, "employee-limit-reached", "Seu plano permite 10 funcionários; fale com o suporte.")));
    renderWithProviders(<EmployeeCreateView />);

    await submit();

    expect(await screen.findByRole("alert")).toHaveTextContent("Seu plano permite 10 funcionários");
  });

  it("should show the empty state when there is no department", async () => {
    server.use(http.get("*/api/v1/departments", () => HttpResponse.json([])));

    renderWithProviders(<EmployeeCreateView />);

    expect(await screen.findByText(/Nenhum setor disponível/)).toBeVisible();
  });
});
