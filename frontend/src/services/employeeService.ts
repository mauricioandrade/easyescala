import type { EmployeeDetail, EmployeeFilter, EmployeeInput, EmployeeSummary, NewEmployee } from "@/types/employee";
import type { Page } from "@/types/page";
import { withQuery } from "@/utils/queryString";
import { apiGet, requestVersioned, type Versioned } from "./apiClient";

const EMPLOYEES_URL = "/api/v1/employees";

function employeeUrl(id: string): string {
  return `${EMPLOYEES_URL}/${encodeURIComponent(id)}`;
}

export function listEmployees(filter: EmployeeFilter): Promise<Page<EmployeeSummary>> {
  return apiGet<Page<EmployeeSummary>>(withQuery(EMPLOYEES_URL, { ...filter }));
}

export function listJobTitles(): Promise<string[]> {
  return apiGet<string[]>(`${EMPLOYEES_URL}/job-titles`);
}

export function getEmployee(id: string): Promise<Versioned<EmployeeDetail>> {
  return requestVersioned<EmployeeDetail>("GET", employeeUrl(id));
}

export function createEmployee(employee: NewEmployee): Promise<Versioned<EmployeeDetail>> {
  return requestVersioned<EmployeeDetail>("POST", EMPLOYEES_URL, { body: employee });
}

export function updateEmployee(
  id: string,
  change: { input: EmployeeInput; etag: string },
): Promise<Versioned<EmployeeDetail>> {
  return requestVersioned<EmployeeDetail>("PUT", employeeUrl(id), { body: change.input, ifMatch: change.etag });
}
