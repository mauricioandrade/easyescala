import { useId } from "react";
import { Button } from "@/components/ui/button";
import { useShifts } from "@/hooks/useShifts";
import type { DayValue } from "@/types/scheduleGrid";
import { breakShift } from "@/utils/dayChanges";
import type { SelectedDay } from "@/utils/gridSelection";

type BreakPickerProps = { days: SelectedDay[]; isPending: boolean; onPick: (value: DayValue) => void };

export function BreakPicker({ days, isPending, onPick }: BreakPickerProps) {
  const titleId = useId();
  const shift = breakShift(days, useShifts("ACTIVE").data ?? []);
  if (!shift) return null;
  return (
    <div role="group" aria-labelledby={titleId} className="grid gap-2 border-t pt-3">
      <p id={titleId} className="font-medium">Trocar só o café ({shift.name})</p>
      <div className="flex flex-wrap gap-2">
        {shift.breakSlots.map((slot) => (
          <Button key={slot} type="button" size="sm" disabled={isPending}
            variant={days.every(({ cell }) => cell.breakStart === slot) ? "secondary" : "outline"}
            aria-pressed={days.every(({ cell }) => cell.breakStart === slot)}
            onClick={() => onPick({ kind: "WORK", shiftId: shift.id, breakStart: slot })}>
            {slot}
          </Button>
        ))}
      </div>
    </div>
  );
}
