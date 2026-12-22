import type { MyEmployee } from "@/types/me";

export function myEmployee(overrides: Partial<MyEmployee> = {}): MyEmployee {
  return {
    name: "João Frentista",
    jobTitle: "Frentista",
    department: { id: "d-1", name: "Pista" },
    establishment: { id: "e-1", name: "Posto Centro" },
    status: "ACTIVE",
    ...overrides,
  };
}
