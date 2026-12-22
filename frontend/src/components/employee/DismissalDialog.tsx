import { useId } from "react";
import { useDialogState } from "@/hooks/useDialogState";
import { useDismissalForm } from "@/hooks/useEmployeeCommandForms";
import type { Versioned } from "@/services/apiClient";
import type { EmployeeDetail } from "@/types/employee";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";
import { FormDialog } from "../structure/FormDialog";
import { DateField } from "./DateField";

const HEADING = {
  title: "Desligar funcionário",
  description: "Até essa data ele continua ativo. Depois, o acesso ao app é desativado. Uma data futura pode ser "
    + "cancelada até o dia.",
};

export function DismissalDialog({ employee }: { employee: Versioned<EmployeeDetail> }) {
  const id = useId();
  const dialog = useDialogState();
  const form = useDismissalForm(employee, dialog.close);
  return (
    <FormDialog open={dialog.isOpen} onOpenChange={(open) => dialog.change(open, form.reset)}
      trigger={{ label: "Desligar", variant: "outline" }} heading={HEADING}>
      <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
        <FormAlert message={form.serverError} />
        <DateField id={`${id}-date`} label="Último dia de trabalho" registration={form.register("dismissalDate")}
          error={form.errors.dismissalDate?.message} />
        <SubmitButton label="Desligar" pendingLabel="Desligando…" isPending={form.isPending} />
      </form>
    </FormDialog>
  );
}
