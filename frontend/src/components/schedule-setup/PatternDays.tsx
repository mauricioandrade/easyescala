import { useRef } from "react";
import { Button } from "@/components/ui/button";
import type { PatternForm } from "@/hooks/usePatternForm";
import { cycleLength, MAX_CYCLE_DAYS } from "@/utils/patternRules";
import type { SelectOption } from "../SelectField";
import { PatternDayRow } from "./PatternDayRow";

type PatternDaysProps = { id: string; form: PatternForm; options: SelectOption[] };

export function PatternDays({ id, form, options }: PatternDaysProps) {
  const list = useRef<HTMLOListElement>(null);
  const error = form.errors.positions?.message ?? form.errors.positions?.root?.message;
  const removeDay = (index: number) => {
    form.removeDay(index);
    list.current?.focus();
  };
  return (
    <div className="grid gap-2">
      <p role="status" className="text-sm font-medium">Ciclo: {cycleLength(form.dayIds.length)}</p>
      <ol ref={list} tabIndex={-1} aria-label="Dias do ciclo" className="grid max-h-60 gap-2 overflow-y-auto overscroll-contain p-1">
        {form.dayIds.map((dayId, index) => (
          <PatternDayRow key={dayId} id={`${id}-${dayId}`} day={index + 1} options={options}
            registration={form.register(`positions.${index}.shiftId`)} onRemove={() => removeDay(index)} />
        ))}
      </ol>
      {error && <p role="alert" className="text-sm text-destructive">{error}</p>}
      <Button type="button" variant="outline" size="sm" disabled={form.dayIds.length >= MAX_CYCLE_DAYS}
        onClick={form.addDay}>
        Adicionar dia
      </Button>
    </div>
  );
}
