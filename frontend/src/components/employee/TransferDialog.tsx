import { useId } from "react";
import { useDepartmentOptions } from "@/hooks/useDepartmentOptions";
import { useDialogState } from "@/hooks/useDialogState";
import { useTransferForm } from "@/hooks/useEmployeeCommandForms";
import type { Versioned } from "@/services/apiClient";
import type { EmployeeDetail } from "@/types/employee";
import { departmentSelectOptions } from "@/utils/departmentSelectOptions";
import { FormAlert } from "../FormAlert";
import { SelectField } from "../SelectField";
import { SubmitButton } from "../SubmitButton";
import { FormDialog } from "../structure/FormDialog";
import { DateField } from "./DateField";

const HEADING = { title: "Transferir de setor", description: "A transferência vale a partir da data de início." };

export function TransferDialog({ employee }: { employee: Versioned<EmployeeDetail> }) {
  const id = useId();
  const dialog = useDialogState();
  const form = useTransferForm(employee, dialog.close);
  const options = departmentSelectOptions(useDepartmentOptions().data ?? [],
    { excludedId: employee.data.department.id, alwaysAsk: true });
  return (
    <FormDialog open={dialog.isOpen} onOpenChange={(open) => dialog.change(open, form.reset)}
      trigger={{ label: "Transferir", variant: "outline" }} heading={HEADING}>
      <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
        <FormAlert message={form.serverError} />
        <SelectField id={`${id}-department`} label="Novo setor" options={options}
          registration={form.register("departmentId")} error={form.errors.departmentId?.message} />
        <DateField id={`${id}-start`} label="Começa em" registration={form.register("startDate")}
          error={form.errors.startDate?.message} />
        <SubmitButton label="Transferir" pendingLabel="Transferindo…" isPending={form.isPending} />
      </form>
    </FormDialog>
  );
}
