import { Link } from "react-router";
import { buttonVariants } from "@/components/ui/button";
import type { Versioned } from "@/services/apiClient";
import type { EmployeeDetail } from "@/types/employee";
import { availableActions } from "@/utils/employeeActionRules";
import { employeeEditPath } from "@/utils/sessionRoutes";
import { CancelDismissalButton } from "./CancelDismissalButton";
import { DismissalDialog } from "./DismissalDialog";
import { ReadmissionDialog } from "./ReadmissionDialog";
import { TransferDialog } from "./TransferDialog";

export function EmployeeActions({ employee }: { employee: Versioned<EmployeeDetail> }) {
  const actions = availableActions(employee.data);
  return (
    <div className="flex flex-wrap items-center gap-2">
      <Link to={employeeEditPath(employee.data.id)} className={buttonVariants({ variant: "outline", size: "sm" })}>
        Editar dados
      </Link>
      {actions.transfer && <TransferDialog employee={employee} />}
      {actions.dismiss && <DismissalDialog employee={employee} />}
      {actions.cancelDismissal && <CancelDismissalButton employee={employee} />}
      {actions.readmit && <ReadmissionDialog employee={employee} />}
    </div>
  );
}
