import { useId } from "react";
import { useDialogState } from "@/hooks/useDialogState";
import { useKnownWarningForm } from "@/hooks/useKnownWarningForm";
import type { GridRow } from "@/types/scheduleGrid";
import type { ViolationGroup } from "@/utils/violationMessages";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";
import { TextAreaField } from "../TextAreaField";
import { FormDialog } from "../structure/FormDialog";
import { WarnedEmployees } from "./WarnedEmployees";

const DESCRIPTION = "Neste e nos próximos meses, este aviso não pede mais confirmação para os escolhidos. "
  + "Ele continua visível, e você pode desfazer.";

type KnownWarningDialogProps = { group: ViolationGroup; employees: Pick<GridRow, "employeeId" | "name">[] };

export function KnownWarningDialog({ group, employees }: KnownWarningDialogProps) {
  const id = useId();
  const dialog = useDialogState();
  const form = useKnownWarningForm(group, dialog.close);
  const trigger = { label: "Marcar como conhecido", ariaLabel: `Marcar como conhecido: ${group.title}`,
    variant: "outline" as const };
  return (
    <div>
      <FormDialog open={dialog.isOpen} onOpenChange={(open) => dialog.change(open, form.reset)} trigger={trigger}
        heading={{ title: group.title, description: DESCRIPTION }}>
        <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
          <FormAlert message={form.serverError} />
          <WarnedEmployees registration={form.register("employeeIds")} error={form.errors.employeeIds?.message}
            employees={employees.filter(({ employeeId }) => group.employeeIds.includes(employeeId))} />
          <TextAreaField id={`${id}-reason`} label="Motivo" hint="Por exemplo: acordo com a equipe."
            registration={form.register("reason")} error={form.errors.reason?.message} />
          <SubmitButton label="Marcar" pendingLabel="Marcando…" isPending={form.isPending} />
        </form>
      </FormDialog>
    </div>
  );
}
