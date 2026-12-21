import type { CompanyRole } from "@/types/session";

export const ROLE_LABELS: Record<CompanyRole, string> = {
  COMPANY_ADMIN: "Administrador",
  MANAGER: "Gestor",
  EMPLOYEE: "Funcionário",
};
