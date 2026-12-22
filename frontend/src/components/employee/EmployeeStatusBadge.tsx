import type { EmployeeStatus } from "@/types/employee";
import { formatDate } from "@/utils/formatDate";
import { StatusBadge } from "../StatusBadge";

type EmployeeStatusBadgeProps = { status: EmployeeStatus; scheduledDismissalDate?: string | null };

export function EmployeeStatusBadge({ status, scheduledDismissalDate }: EmployeeStatusBadgeProps) {
  return (
    <span className="inline-flex flex-wrap items-center gap-1">
      <StatusBadge status={status} />
      {scheduledDismissalDate && (
        <span className="text-xs text-muted-foreground">Desligamento em {formatDate(scheduledDismissalDate)}</span>
      )}
    </span>
  );
}
