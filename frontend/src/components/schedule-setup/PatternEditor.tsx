import { useId } from "react";
import { usePatternForm } from "@/hooks/usePatternForm";
import type { SchedulePattern, Shift } from "@/types/schedule";
import { dayOptions } from "@/utils/patternRules";
import { CheckboxField } from "../CheckboxField";
import { FormAlert } from "../FormAlert";
import { SubmitButton } from "../SubmitButton";
import { TextField } from "../TextField";
import { PatternDays } from "./PatternDays";
import { PatternTemplatePicker } from "./PatternTemplatePicker";
import { TWELVE_BY_THIRTY_SIX_HINT } from "./scheduleSetupOptions";

type PatternEditorProps = { pattern?: SchedulePattern; shifts: Shift[]; onDone: () => void };

export function PatternEditor({ pattern, shifts, onDone }: PatternEditorProps) {
  const id = useId();
  const form = usePatternForm(pattern, onDone);
  return (
    <form noValidate onSubmit={form.onSubmit} className="grid gap-4">
      <FormAlert message={form.serverError} />
      {!pattern && <PatternTemplatePicker shifts={shifts} onApply={form.applyTemplate} />}
      <TextField id={`${id}-name`} label="Nome" registration={form.register("name")}
        error={form.errors.name?.message} />
      <PatternDays id={id} form={form} options={dayOptions(shifts, pattern?.positions ?? [])} />
      <CheckboxField id={`${id}-12x36`} label="É uma escala 12x36" hint={TWELVE_BY_THIRTY_SIX_HINT}
        registration={form.register("twelveByThirtySix")} />
      <SubmitButton label="Salvar" pendingLabel="Salvando…" isPending={form.isPending} />
    </form>
  );
}
