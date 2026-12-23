import { useId } from "react";
import { useHolidayForm } from "@/hooks/useHolidayForm";
import { LOCAL_SCOPE_OPTIONS } from "@/utils/holidayRules";
import { FormAlert } from "../FormAlert";
import { SelectField } from "../SelectField";
import { SubmitButton } from "../SubmitButton";
import { TextField } from "../TextField";

export function HolidayForm({ establishmentId, onDone }: { establishmentId: string; onDone: () => void }) {
  const id = useId();
  const form = useHolidayForm(establishmentId, onDone);
  return (
    <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
      <FormAlert message={form.serverError} />
      <TextField id={`${id}-date`} label="Data" type="date" registration={form.register("date")}
        error={form.errors.date?.message} />
      <TextField id={`${id}-name`} label="Nome" registration={form.register("name")}
        error={form.errors.name?.message} />
      <SelectField id={`${id}-scope`} label="Tipo" options={LOCAL_SCOPE_OPTIONS}
        registration={form.register("scope")} error={form.errors.scope?.message} />
      <SubmitButton label="Salvar" pendingLabel="Salvando…" isPending={form.isPending} />
    </form>
  );
}
