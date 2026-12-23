import { screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { departmentOption } from "@/test/fixtures/structure";
import { captureRequests } from "@/test/mocks/capture";
import { server } from "@/test/mocks/server";
import { fillEmployee } from "@/test/employeeForm";
import { renderWithProviders } from "@/test/renderWithProviders";
import { EmployeeCreateView } from "./EmployeeCreateView";

describe("EmployeeCreateView form", () => {
  it("should preselect the only department and send the CPF with digits only", async () => {
    const calls = captureRequests("post", "*/api/v1/employees", { id: "emp-1", name: "João Frentista" });
    renderWithProviders(<EmployeeCreateView />);

    await fillEmployee();
    expect(screen.getByLabelText("Setor")).toHaveValue("d-1");
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    expect(calls[0]?.body).toEqual({
      name: "João Frentista", cpf: "52998224725", jobTitle: "Frentista", admissionDate: "2026-12-22",
      weeklyContractHours: 42.5, unhealthy: false, hypersufficient: false, departmentId: "d-1",
      sendInvitation: false,
    });
  });

  it("should ask to choose a department when there are several", async () => {
    server.use(http.get("*/api/v1/departments", () =>
      HttpResponse.json([departmentOption(), departmentOption({ id: "d-2", name: "Caixa" })])));
    renderWithProviders(<EmployeeCreateView />);

    await fillEmployee();
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    expect(await screen.findByText("Escolha o setor.")).toBeVisible();
  });

  it("should validate the format before sending", async () => {
    renderWithProviders(<EmployeeCreateView />);

    await fillEmployee({ cpf: "123", hours: "muitas" });
    await userEvent.type(screen.getByLabelText("E-mail (opcional)"), "joao@");
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    expect(await screen.findByText("Informe os 11 dígitos do CPF.")).toBeVisible();
    expect(screen.getByText("Informe um e-mail válido.")).toBeVisible();
    expect(screen.getByText("Informe as horas por semana, como 44.")).toBeVisible();
  });

  it("should enable the invitation only with an e-mail", async () => {
    renderWithProviders(<EmployeeCreateView />);
    const invitation = await screen.findByLabelText("Enviar convite de acesso ao app");
    expect(invitation).toBeDisabled();

    await userEvent.type(screen.getByLabelText("E-mail (opcional)"), "joao@posto.com");

    expect(invitation).toBeEnabled();
  });

  it("should suggest the job titles already used", async () => {
    renderWithProviders(<EmployeeCreateView />);

    await screen.findByLabelText("Cargo");

    await waitFor(() => expect(document.querySelectorAll("datalist option")).toHaveLength(2));
  });
});
