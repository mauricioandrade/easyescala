import { useId } from "react";
import { useDialogState } from "@/hooks/useDialogState";
import { useHolidayOpeningForm } from "@/hooks/useHolidayOpeningForm";
import type { HolidayOpening } from "@/types/employeeSchedule";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";
import { TextAreaField } from "../TextAreaField";
import { TextField } from "../TextField";
import { FormDialog } from "../structure/FormDialog";
import { DateField } from "./DateField";

const HEADING = { title: "Saldo inicial de feriados", description: "O que ele já tinha antes de usar o EasyEscala." };

type HolidayOpeningDialogProps = { employeeId: string; opening: HolidayOpening | null };

export function HolidayOpeningDialog({ employeeId, opening }: HolidayOpeningDialogProps) {
  const id = useId();
  const dialog = useDialogState();
  const { register, errors, ...form } = useHolidayOpeningForm({ employeeId, opening }, dialog.close);
  return (
    <FormDialog open={dialog.isOpen} onOpenChange={(open) => dialog.change(open, form.reset)}
      trigger={{ label: "Informar saldo inicial", variant: "outline" }} heading={HEADING}>
      <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
        <FormAlert message={form.serverError} />
        <DateField id={`${id}-date`} label="Data do saldo" registration={register("asOf")}
          error={errors.asOf?.message} />
        <TextField id={`${id}-owed`} label="Folgas devidas" inputMode="numeric" registration={register("owedDays")}
          error={errors.owedDays?.message} />
        <TextField id={`${id}-worked`} label="Feriados trabalhados no ano" inputMode="numeric"
          registration={register("holidaysWorkedInYear")} error={errors.holidaysWorkedInYear?.message} />
        <TextAreaField id={`${id}-note`} label="Observação" registration={register("note")}
          error={errors.note?.message} />
        <SubmitButton label="Salvar" pendingLabel="Salvando…" isPending={form.isPending} />
      </form>
    </FormDialog>
  );
}
