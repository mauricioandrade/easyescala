import { useId } from "react";
import { useScheduleSettingsForm } from "@/hooks/useScheduleSettingsForm";
import type { Versioned } from "@/services/apiClient";
import type { ScheduleSettings } from "@/types/schedule";
import { CheckboxField } from "../CheckboxField";
import { FormAlert } from "../FormAlert";
import { SelectField } from "../SelectField";
import { SubmitButton } from "../SubmitButton";
import { COMMERCE_HINT, WEEKDAY_OPTIONS } from "./scheduleSetupOptions";

export function ScheduleSettingsForm({ settings }: { settings: Versioned<ScheduleSettings> }) {
  const id = useId();
  const form = useScheduleSettingsForm(settings);
  return (
    <form noValidate onSubmit={form.onSubmit} className="grid max-w-md gap-4">
      <FormAlert message={form.serverError} />
      <SelectField id={`${id}-week`} label="A semana da escala começa em" options={WEEKDAY_OPTIONS}
        registration={form.register("weekStart")} />
      <CheckboxField id={`${id}-commerce`} label="A empresa é de comércio" hint={COMMERCE_HINT}
        registration={form.register("commerce")} />
      <SubmitButton label="Salvar" pendingLabel="Salvando…" isPending={form.isPending} />
    </form>
  );
}
