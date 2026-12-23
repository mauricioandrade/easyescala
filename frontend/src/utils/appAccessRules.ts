import type { AppAccess, EmployeeDetail } from "@/types/employee";

export const APP_ACCESS_DESCRIPTIONS: Record<AppAccess, string> = {
  NONE: "O funcionário ainda não foi convidado para o app.",
  INVITED: "O convite foi enviado por e-mail e vale por 72 horas.",
  ACTIVE: "O funcionário entra no app e consulta os próprios dados.",
  INACTIVE: "O acesso foi desativado no desligamento e volta na readmissão.",
};

export function inviteBlocker(employee: EmployeeDetail): string | undefined {
  if (employee.status === "DISMISSED") return "Funcionário desligado não pode ser convidado.";
  if (!employee.email) return "Cadastre o e-mail do funcionário para enviar o convite.";
  return undefined;
}
