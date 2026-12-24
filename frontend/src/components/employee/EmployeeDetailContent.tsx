import type { Versioned } from "@/services/apiClient";
import type { EmployeeDetail } from "@/types/employee";
import { formatDate } from "@/utils/formatDate";
import { AppAccessCard } from "./AppAccessCard";
import { EmployeeActions } from "./EmployeeActions";
import { EmployeeDataList } from "./EmployeeDataList";
import { EmployeeHistory } from "./EmployeeHistory";
import { EmployeeStatusBadge } from "./EmployeeStatusBadge";
import { EmployeeWarnings } from "./EmployeeWarnings";
import { HolidayBalanceCard } from "./HolidayBalanceCard";
import { PatternAssignmentCard } from "./PatternAssignmentCard";
import { PendingTransferNotice } from "./PendingTransferNotice";

function readOnlyMessage(employee: EmployeeDetail): string {
  const start = employee.pendingTransfer ? ` em ${formatDate(employee.pendingTransfer.startDate)}` : "";
  return `Transferência para o seu setor${start}. Até lá, você só pode consultar este funcionário.`;
}

export function EmployeeDetailContent({ employee }: { employee: Versioned<EmployeeDetail> }) {
  const detail = employee.data;
  return (
    <div className="grid gap-4">
      <EmployeeStatusBadge status={detail.status} scheduledDismissalDate={detail.scheduledDismissalDate} />
      {detail.readOnly && <p role="status" className="text-sm text-muted-foreground">{readOnlyMessage(detail)}</p>}
      <EmployeeWarnings warnings={detail.warnings} />
      <PendingTransferNotice employee={employee} />
      {!detail.readOnly && <EmployeeActions employee={employee} />}
      <div className="grid gap-4 md:grid-cols-2">
        <EmployeeDataList employee={detail} />
        <AppAccessCard employee={detail} />
        <PatternAssignmentCard employee={detail} />
        <HolidayBalanceCard employee={detail} />
      </div>
      <EmployeeHistory history={detail.history} />
    </div>
  );
}
