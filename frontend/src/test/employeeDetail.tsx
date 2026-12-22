import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import type { EmployeeDetail } from "@/types/employee";
import { EMPLOYEE_ETAG, employeeDetail } from "@/test/fixtures/employee";
import { departmentOption } from "@/test/fixtures/structure";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { EmployeeDetailView } from "@/views/EmployeeDetailView";

export function mockEmployee(overrides: Partial<EmployeeDetail> = {}): void {
  server.use(
    http.get("*/api/v1/employees/emp-1", () =>
      HttpResponse.json(employeeDetail(overrides), { headers: { ETag: EMPLOYEE_ETAG } })),
    http.get("*/api/v1/departments", () =>
      HttpResponse.json([departmentOption(), departmentOption({ id: "d-2", name: "Caixa" })])),
  );
}

export function renderDetail(overrides: Partial<EmployeeDetail> = {}): void {
  mockEmployee(overrides);
  renderWithProviders(
    <Routes><Route path="/funcionarios/:employeeId" element={<EmployeeDetailView />} /></Routes>,
    "/funcionarios/emp-1",
  );
}
