import type { EmployeeDetail } from "@/types/employee";

export type EmployeeActions = { transfer: boolean; dismiss: boolean; cancelDismissal: boolean; readmit: boolean };

export function availableActions(employee: EmployeeDetail): EmployeeActions {
  const isDismissed = employee.status === "DISMISSED";
  return {
    transfer: !isDismissed && !employee.pendingTransfer,
    dismiss: !isDismissed && !employee.scheduledDismissalDate,
    cancelDismissal: Boolean(employee.scheduledDismissalDate),
    readmit: isDismissed,
  };
}
