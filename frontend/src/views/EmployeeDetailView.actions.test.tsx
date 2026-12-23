import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http } from "msw";
import { describe, expect, it, vi } from "vitest";
import { EMPLOYEE_ETAG, employeeDetail } from "@/test/fixtures/employee";
import { renderDetail } from "@/test/employeeDetail";
import { captureRequests } from "@/test/mocks/capture";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";

async function openDialog(trigger: string) {
  await userEvent.click(await screen.findByRole("button", { name: trigger }));
  return screen.findByRole("dialog");
}

describe("EmployeeDetailView actions", () => {
  it("should validate and send a transfer with If-Match", async () => {
    const calls = captureRequests("post", "*/api/v1/employees/emp-1/transfers", employeeDetail());
    renderDetail();

    const dialog = await openDialog("Transferir");
    await userEvent.click(within(dialog).getByRole("button", { name: "Transferir" }));
    expect(await within(dialog).findByText("Escolha o setor.")).toBeVisible();
    expect(within(dialog).getByText("Informe a data de início.")).toBeVisible();
    await userEvent.selectOptions(within(dialog).getByLabelText("Novo setor"), "d-2");
    await userEvent.type(within(dialog).getByLabelText("Começa em"), "2027-02-01");
    await userEvent.click(within(dialog).getByRole("button", { name: "Transferir" }));

    await vi.waitFor(() => expect(calls).toHaveLength(1));
    expect(calls[0].body).toEqual({ departmentId: "d-2", startDate: "2027-02-01" });
    expect(calls[0].ifMatch).toBe(EMPLOYEE_ETAG);
    expect(within(dialog).queryByRole("option", { name: "Posto Centro · Pista" })).not.toBeInTheDocument();
  });

  it("should show the rule broken by a dismissal", async () => {
    server.use(http.post("*/api/v1/employees/emp-1/dismissal", () =>
      problem(422, "dismissal-before-admission", "O desligamento não pode ser antes da admissão.")));
    renderDetail();

    const dialog = await openDialog("Desligar");
    await userEvent.type(within(dialog).getByLabelText("Último dia de trabalho"), "2025-01-01");
    await userEvent.click(within(dialog).getByRole("button", { name: "Desligar" }));

    expect(await within(dialog).findByRole("alert")).toHaveTextContent("não pode ser antes da admissão");
  });

  it("should ask to reload when the employee changed before the readmission", async () => {
    server.use(http.post("*/api/v1/employees/emp-1/readmission", () => problem(412, "stale", "Versão antiga.")));
    renderDetail({ status: "DISMISSED" });

    const dialog = await openDialog("Readmitir");
    await userEvent.type(within(dialog).getByLabelText("Data da nova admissão"), "2027-01-10");
    await userEvent.selectOptions(within(dialog).getByLabelText("Setor"), "d-1");
    await userEvent.click(within(dialog).getByRole("button", { name: "Readmitir" }));

    expect(await within(dialog).findByRole("alert")).toHaveTextContent("Recarregue a tela");
  });

  it("should cancel a scheduled dismissal after confirmation", async () => {
    const calls = captureRequests("delete", "*/api/v1/employees/emp-1/dismissal", employeeDetail());
    renderDetail({ scheduledDismissalDate: "2027-01-31" });

    await openDialog("Cancelar desligamento");
    await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Cancelar desligamento" }));

    await vi.waitFor(() => expect(calls).toHaveLength(1));
    expect(calls[0].ifMatch).toBe(EMPLOYEE_ETAG);
  });
});
