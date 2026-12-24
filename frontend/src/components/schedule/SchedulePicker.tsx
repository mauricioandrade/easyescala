import { useId } from "react";
import { ChevronLeft, ChevronRight } from "lucide-react";
import { Button } from "@/components/ui/button";
import type { DepartmentOption } from "@/types/structure";
import type { ScheduleRef } from "@/types/scheduleGrid";
import { departmentSelectOptions } from "@/utils/departmentSelectOptions";
import { monthLabel, shiftMonth } from "@/utils/scheduleMonth";
import { LabeledSelect } from "../schedule-setup/LabeledSelect";

type SchedulePickerProps = ScheduleRef & {
  departments: DepartmentOption[];
  onDepartmentChange: (departmentId: string) => void;
  onMonthChange: (month: string) => void;
};

export function SchedulePicker(
  { departments, departmentId, month, onDepartmentChange, onMonthChange }: SchedulePickerProps,
) {
  const id = useId();
  return (
    <div className="flex flex-wrap items-end gap-4">
      <div className="w-full max-w-xs">
        <LabeledSelect id={`${id}-department`} label="Setor" value={departmentId}
          options={departmentSelectOptions(departments)} onChange={onDepartmentChange} />
      </div>
      <div role="group" aria-label="Mês" className="flex items-center gap-1">
        <Button type="button" variant="outline" size="icon" aria-label="Mês anterior"
          onClick={() => onMonthChange(shiftMonth(month, -1))}><ChevronLeft aria-hidden="true" /></Button>
        <p aria-live="polite" className="min-w-40 text-center text-sm font-medium">{monthLabel(month)}</p>
        <Button type="button" variant="outline" size="icon" aria-label="Próximo mês"
          onClick={() => onMonthChange(shiftMonth(month, 1))}><ChevronRight aria-hidden="true" /></Button>
      </div>
    </div>
  );
}
