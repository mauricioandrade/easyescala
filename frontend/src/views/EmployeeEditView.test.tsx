import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it, vi } from "vitest";
import { EMPLOYEE_ETAG, employeeDetail } from "@/test/fixtures/employee";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { EmployeeEditView } from "./EmployeeEditView";

function renderEdit() {
  renderWithProviders(
    <Routes><Route path="/funcionarios/:employeeId/editar" element={<EmployeeEditView />} /></Routes>,
    "/funcionarios/emp-1/editar",
  );
}

describe("EmployeeEditView", () => {
  it("should send the changes with If-Match", async () => {
    let ifMatch: string | null = null;
    server.use(http.put("*/api/v1/employees/emp-1", ({ request }) => {
      ifMatch = request.headers.get("If-Match");
      return HttpResponse.json(employeeDetail());
    }));
    renderEdit();

    expect(await screen.findByLabelText("CPF")).toHaveValue("529.982.247-25");
    await userEvent.clear(screen.getByLabelText("Cargo"));
    await userEvent.type(screen.getByLabelText("Cargo"), "Caixa");
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    await vi.waitFor(() => expect(ifMatch).toBe(EMPLOYEE_ETAG));
  });

  it("should ask to reload when someone changed the employee first", async () => {
    server.use(http.put("*/api/v1/employees/emp-1", () => problem(412, "stale-version", "Versão antiga.")));
    renderEdit();

    await userEvent.click(await screen.findByRole("button", { name: "Salvar" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Recarregue a tela");
  });

  it("should show the backend warnings with their source", async () => {
    server.use(http.get("*/api/v1/employees/emp-1", () => HttpResponse.json(employeeDetail({
      warnings: [{ code: "w", severity: "LEGAL_WARNING", message: "Passa do limite semanal.", legalSource: "CLT" }],
    }), { headers: { ETag: EMPLOYEE_ETAG } })));

    renderEdit();

    expect(await screen.findByText("Passa do limite semanal.")).toBeVisible();
    expect(screen.getByText("Fonte: CLT")).toBeVisible();
  });

  it("should not offer the form for a read-only employee", async () => {
    server.use(http.get("*/api/v1/employees/emp-1", () =>
      HttpResponse.json(employeeDetail({ readOnly: true }), { headers: { ETag: EMPLOYEE_ETAG } })));

    renderEdit();

    expect(await screen.findByText(/só pode alterar os dados depois/)).toBeVisible();
    expect(screen.queryByRole("button", { name: "Salvar" })).not.toBeInTheDocument();
  });
});
