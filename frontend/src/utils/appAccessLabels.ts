import type { AppAccess } from "@/types/employee";

export const APP_ACCESS_LABELS: Record<AppAccess, string> = {
  NONE: "Sem convite",
  INVITED: "Convidado",
  ACTIVE: "Ativo",
  INACTIVE: "Desativado",
};
