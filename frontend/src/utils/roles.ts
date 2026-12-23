import type { CompanyRole } from "@/types/session";

export const ADMIN_ONLY: readonly CompanyRole[] = ["COMPANY_ADMIN"];
export const MANAGEMENT_ROLES: readonly CompanyRole[] = ["COMPANY_ADMIN", "MANAGER"];
export const ALL_COMPANY_ROLES: readonly CompanyRole[] = ["COMPANY_ADMIN", "MANAGER", "EMPLOYEE"];

export const ROLE_LABELS: Record<CompanyRole, string> = {
  COMPANY_ADMIN: "Administrador",
  MANAGER: "Gestor",
  EMPLOYEE: "Funcionário",
};
