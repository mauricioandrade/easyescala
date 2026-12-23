import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it, vi } from "vitest";
import { employeeDetail } from "@/test/fixtures/employee";
import { captureRequests } from "@/test/mocks/capture";
import { renderWithProviders } from "@/test/renderWithProviders";
import type { EmployeeDetail } from "@/types/employee";
import { AppAccessCard } from "./AppAccessCard";

function renderCard(overrides: Partial<EmployeeDetail>) {
  renderWithProviders(<AppAccessCard employee={employeeDetail(overrides)} />);
}

describe("AppAccessCard", () => {
  it("should block the invitation of an employee without e-mail", () => {
    renderCard({ appAccess: "NONE", email: null });

    const button = screen.getByRole("button", { name: "Convidar para o app" });
    expect(button).toBeDisabled();
    expect(button).toHaveAccessibleDescription("Cadastre o e-mail do funcionário para enviar o convite.");
  });

  it("should block the invitation of a dismissed employee", () => {
    renderCard({ appAccess: "NONE", email: "joao@posto.com", status: "DISMISSED" });

    expect(screen.getByText("Funcionário desligado não pode ser convidado.")).toBeVisible();
  });

  it("should invite an employee with e-mail", async () => {
    const calls = captureRequests("post", "*/api/v1/employees/emp-1/invitation", employeeDetail());
    renderCard({ appAccess: "NONE", email: "joao@posto.com" });

    await userEvent.click(screen.getByRole("button", { name: "Convidar para o app" }));

    await vi.waitFor(() => expect(calls).toHaveLength(1));
  });

  it("should resend or cancel a pending invitation", async () => {
    const calls = captureRequests("delete", "*/api/v1/employees/emp-1/invitation");
    renderCard({ appAccess: "INVITED", email: "joao@posto.com" });

    expect(screen.getByText("Convidado.")).toBeVisible();
    expect(screen.getByRole("button", { name: "Reenviar convite" })).toBeEnabled();
    await userEvent.click(screen.getByRole("button", { name: "Cancelar convite" }));
    await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Cancelar convite" }));

    await vi.waitFor(() => expect(calls).toHaveLength(1));
  });

  it.each([
    ["ACTIVE", "Ativo.", "consulta os próprios dados"],
    ["INACTIVE", "Desativado.", "volta na readmissão"],
  ] as const)("should describe the %s access without actions", (appAccess, label, description) => {
    renderCard({ appAccess, email: "joao@posto.com" });

    expect(screen.getByText(label)).toBeVisible();
    expect(screen.getByText(new RegExp(description))).toBeVisible();
    expect(screen.queryByRole("button")).not.toBeInTheDocument();
  });
});
