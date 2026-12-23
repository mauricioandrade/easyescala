import { useId } from "react";
import { useDepartmentOptions } from "@/hooks/useDepartmentOptions";
import { useDialogState } from "@/hooks/useDialogState";
import { useReadmissionForm } from "@/hooks/useEmployeeCommandForms";
import type { Versioned } from "@/services/apiClient";
import type { EmployeeDetail } from "@/types/employee";
import { departmentSelectOptions } from "@/utils/departmentSelectOptions";
import { FormAlert } from "../FormAlert";
import { SelectField } from "../SelectField";
import { SubmitButton } from "../SubmitButton";
import { FormDialog } from "../structure/FormDialog";
import { DateField } from "./DateField";

const HEADING = { title: "Readmitir funcionário", description: "Abre um novo vínculo com a empresa." };

export function ReadmissionDialog({ employee }: { employee: Versioned<EmployeeDetail> }) {
  const id = useId();
  const dialog = useDialogState();
  const form = useReadmissionForm(employee, dialog.close);
  const options = departmentSelectOptions(useDepartmentOptions().data ?? [], { alwaysAsk: true });
  return (
    <FormDialog open={dialog.isOpen} onOpenChange={(open) => dialog.change(open, form.reset)}
      trigger={{ label: "Readmitir", variant: "default" }} heading={HEADING}>
      <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
        <FormAlert message={form.serverError} />
        <DateField id={`${id}-date`} label="Data da nova admissão" registration={form.register("admissionDate")}
          error={form.errors.admissionDate?.message} />
        <SelectField id={`${id}-department`} label="Setor" options={options}
          registration={form.register("departmentId")} error={form.errors.departmentId?.message} />
        <SubmitButton label="Readmitir" pendingLabel="Readmitindo…" isPending={form.isPending} />
      </form>
    </FormDialog>
  );
}
