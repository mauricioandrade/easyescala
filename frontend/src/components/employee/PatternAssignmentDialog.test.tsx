import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { employeeDetail } from "@/test/fixtures/employee";
import { patternAssignment } from "@/test/fixtures/employeeSchedule";
import { captureRequests } from "@/test/mocks/capture";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import type { EmployeeDetail } from "@/types/employee";
import { PatternAssignmentCard } from "./PatternAssignmentCard";

const URL = "*/api/v1/employees/emp-1/pattern-assignments";

async function openDialog() {
  renderWithProviders(<PatternAssignmentCard employee={employeeDetail()} />);
  await userEvent.click(await screen.findByRole("button", { name: "Trocar padrão" }));
  const dialog = within(screen.getByRole("dialog"));
  await dialog.findByLabelText("Padrão");
  return dialog;
}

describe("PatternAssignmentDialog", () => {
  it("should assign the pattern with a day changed only for the employee", async () => {
    const calls = captureRequests("post", URL, patternAssignment());
    const dialog = await openDialog();

    await userEvent.selectOptions(dialog.getByLabelText("Dia 2 (dom 03/01)"), "Folga");
    await userEvent.click(dialog.getByRole("button", { name: "Atribuir" }));

    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(calls[0]?.body).toMatchObject({ patternId: "p-1", anchorDate: "2027-01-02",
      overrides: [{ position: 1, shiftId: null }] });
  });

  it("should preview the warnings until the form changes", async () => {
    const dialog = await openDialog();

    await userEvent.click(dialog.getByRole("button", { name: "Ver prévia" }));

    expect(await dialog.findByText("João Frentista: 9 dias seguidos (06/02 a 14/02)")).toBeVisible();
    expect(within(dialog.getByRole("list", { name: "Dias da prévia" })).getAllByRole("listitem")).toHaveLength(2);
    await userEvent.selectOptions(dialog.getByLabelText("Dia 1 (sáb 02/01)"), "Folga");
    expect(dialog.queryByRole("region", { name: "Prévia" })).not.toBeInTheDocument();
  });

  it("should show a date in the past next to the field", async () => {
    const message = "O padrão só pode começar a valer de hoje em diante.";
    server.use(http.post(URL, () => HttpResponse.json(
      { type: "https://easyescala.com.br/problems/valid-from-in-past", status: 422, detail: message,
        errors: [{ field: "validFrom", message }] }, { status: 422 })));
    const dialog = await openDialog();

    await userEvent.click(dialog.getByRole("button", { name: "Atribuir" }));

    expect(await dialog.findByText(message)).toBeVisible();
    expect(dialog.getByLabelText("Vale a partir de")).toHaveAttribute("aria-invalid", "true");
  });

  it("should list the history from the latest", async () => {
    server.use(http.get(URL, () => HttpResponse.json([
      patternAssignment({ validTo: "2027-02-28" }),
      patternAssignment({ id: "pa-2", patternName: "Caixa", validFrom: "2027-03-01",
        overrides: [{ position: 0, shiftId: null }] })])));

    renderWithProviders(<PatternAssignmentCard employee={employeeDetail()} />);

    const items = await screen.findAllByRole("listitem");
    expect(items.map((item) => item.textContent)).toEqual([
      "Caixa, desde 01/03/2027, com 1 dia ajustado", "Frentistas, de 02/01/2027 a 28/02/2027"]);
  });

  it.each<Partial<EmployeeDetail>>([{ readOnly: true }, { status: "DISMISSED" }])(
    "should not offer the change when the employee is %o", async (overrides) => {
      renderWithProviders(<PatternAssignmentCard employee={employeeDetail(overrides)} />);

      expect(await screen.findByText(/Frentistas, desde/)).toBeVisible();
      expect(screen.queryByRole("button")).not.toBeInTheDocument();
    });
});
