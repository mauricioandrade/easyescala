import { useEmployeeCancel } from "@/hooks/useEmployeeCancel";
import { commandTarget } from "@/hooks/useEmployeeCommandForms";
import type { Versioned } from "@/services/apiClient";
import { cancelDismissal } from "@/services/employeeCommandService";
import type { EmployeeDetail } from "@/types/employee";
import { CancelCommandButton } from "./CancelCommandButton";

const CONTENT = {
  title: "Cancelar desligamento?",
  description: "O funcionário continua ativo, sem data de saída.",
  confirmLabel: "Cancelar desligamento",
};

export function CancelDismissalButton({ employee }: { employee: Versioned<EmployeeDetail> }) {
  const cancel = useEmployeeCancel(() => cancelDismissal(commandTarget(employee)), "Desligamento cancelado.");
  return <CancelCommandButton label="Cancelar desligamento" content={CONTENT} cancel={cancel} />;
}
