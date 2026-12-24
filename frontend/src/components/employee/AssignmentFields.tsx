import type { AssignmentForm } from "@/hooks/usePatternAssignmentForm";
import type { SchedulePattern, Shift } from "@/types/schedule";
import { cycleDayLabel } from "@/utils/assignmentRules";
import { dayOptions } from "@/utils/patternRules";
import { SelectField } from "../SelectField";
import { DateField } from "./DateField";

type AssignmentFieldsProps = { id: string; form: AssignmentForm; patterns: SchedulePattern[]; shifts: Shift[] };

export function AssignmentFields({ id, form, patterns, shifts }: AssignmentFieldsProps) {
  const patternOptions = [{ value: "", label: "Escolha o padrão" },
    ...patterns.map((pattern) => ({ value: pattern.id, label: pattern.name }))];
  const options = dayOptions(shifts, patterns.flatMap((pattern) => pattern.positions));
  const registration = form.register("patternId", { onChange: (event) => form.selectPattern(event.target.value) });
  return (
    <>
      <SelectField id={`${id}-pattern`} label="Padrão" options={patternOptions} registration={registration}
        error={form.errors.patternId?.message} />
      <DateField id={`${id}-anchor`} label="Data do dia 1 do ciclo" registration={form.register("anchorDate")}
        error={form.errors.anchorDate?.message} />
      <DateField id={`${id}-from`} label="Vale a partir de" registration={form.register("validFrom")}
        error={form.errors.validFrom?.message} />
      {form.dayIds.length > 0 && (
        <fieldset className="grid gap-2">
          <legend className="mb-1 text-sm font-medium">Ajustes só para este funcionário</legend>
          {form.dayIds.map((dayId, index) => (
            <SelectField key={dayId} id={`${id}-${dayId}`} label={cycleDayLabel(index, form.anchorDate)}
              options={options} registration={form.register(`days.${index}.shiftId`)} />
          ))}
        </fieldset>
      )}
    </>
  );
}
