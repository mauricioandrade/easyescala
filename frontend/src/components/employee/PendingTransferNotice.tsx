import { useEmployeeCancel } from "@/hooks/useEmployeeCancel";
import { commandTarget } from "@/hooks/useEmployeeCommandForms";
import type { Versioned } from "@/services/apiClient";
import { cancelTransfer } from "@/services/employeeCommandService";
import type { EmployeeDetail } from "@/types/employee";
import { formatDate } from "@/utils/formatDate";
import { CancelCommandButton } from "./CancelCommandButton";

const CONTENT = {
  title: "Cancelar transferência?",
  description: "O funcionário continua no setor atual.",
  confirmLabel: "Cancelar transferência",
};

export function PendingTransferNotice({ employee }: { employee: Versioned<EmployeeDetail> }) {
  const cancel = useEmployeeCancel(() => cancelTransfer(commandTarget(employee)), "Transferência cancelada.");
  const pending = employee.data.pendingTransfer;
  if (!pending) return null;
  return (
    <div role="status" className="flex flex-wrap items-center gap-3 rounded-lg border bg-background p-3 text-sm">
      <p>Transferência para {pending.department.establishmentName} · {pending.department.name} em{" "}
        {formatDate(pending.startDate)}.</p>
      {!employee.data.readOnly && <CancelCommandButton label="Cancelar transferência" content={CONTENT}
        cancel={cancel} />}
    </div>
  );
}
