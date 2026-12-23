import type { EmployeeDetail, EmployeeSummary } from "@/types/employee";

export const EMPLOYEE_ETAG = '"3"';

export function employeeSummary(overrides: Partial<EmployeeSummary> = {}): EmployeeSummary {
  return {
    id: "emp-1",
    name: "João Frentista",
    maskedCpf: "***.456.789-**",
    jobTitle: "Frentista",
    department: { id: "d-1", name: "Pista" },
    establishment: { id: "e-1", name: "Posto Centro" },
    status: "ACTIVE",
    scheduledDismissalDate: null,
    appAccess: "NONE",
    ...overrides,
  };
}

export function employeeDetail(overrides: Partial<EmployeeDetail> = {}): EmployeeDetail {
  const department = { id: "d-1", name: "Pista", establishmentId: "e-1", establishmentName: "Posto Centro" };
  return {
    id: "emp-1",
    name: "João Frentista",
    cpf: "52998224725",
    email: null,
    jobTitle: "Frentista",
    admissionDate: "2026-01-05",
    weeklyContractHours: 44,
    unhealthy: false,
    hypersufficient: false,
    status: "ACTIVE",
    scheduledDismissalDate: null,
    department,
    pendingTransfer: null,
    appAccess: "NONE",
    readOnly: false,
    history: { assignments: [{ id: "a-1", department, startDate: "2026-01-05" }], employments: [] },
    warnings: [],
    ...overrides,
  };
}
