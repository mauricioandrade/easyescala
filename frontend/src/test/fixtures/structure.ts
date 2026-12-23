import type { Department, DepartmentOption, Establishment } from "@/types/structure";

export function department(overrides: Partial<Department> = {}): Department {
  return { id: "d-1", name: "Pista", establishmentId: "e-1", archived: false, ...overrides };
}

export function establishment(overrides: Partial<Establishment> = {}): Establishment {
  return {
    id: "e-1",
    name: "Posto Centro",
    state: "PE",
    city: "Recife",
    archived: false,
    departments: [department()],
    ...overrides,
  };
}

export function departmentOption(overrides: Partial<DepartmentOption> = {}): DepartmentOption {
  return { id: "d-1", name: "Pista", establishmentId: "e-1", establishmentName: "Posto Centro", ...overrides };
}
