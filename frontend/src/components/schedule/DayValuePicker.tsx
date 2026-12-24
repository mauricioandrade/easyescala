import { Button } from "@/components/ui/button";
import type { DayKind, DayValue, ShiftRef } from "@/types/scheduleGrid";
import { DAY_KIND_LABELS } from "@/utils/scheduleCells";

const DAYS_WITHOUT_WORK: Exclude<DayKind, "WORK" | "UNSET">[] = [
  "REST", "HOLIDAY_OFF", "VACATION", "MEDICAL_LEAVE", "OTHER_LEAVE",
];

type DayValuePickerProps = { shifts: ShiftRef[]; isPending: boolean; onPick: (value: DayValue) => void };

export function DayValuePicker({ shifts, isPending, onPick }: DayValuePickerProps) {
  return (
    <>
      <div role="group" aria-label="Turnos" className="flex flex-wrap gap-2">
        {shifts.filter(({ archived }) => !archived).map(({ id, code, name }) => (
          <Button key={id} type="button" variant="outline" disabled={isPending}
            onClick={() => onPick({ kind: "WORK", shiftId: id, breakStart: null })}>
            {code} · {name}
          </Button>
        ))}
      </div>
      <div role="group" aria-label="Folgas e ausências" className="flex flex-wrap gap-2">
        {DAYS_WITHOUT_WORK.map((kind) => (
          <Button key={kind} type="button" variant="outline" disabled={isPending}
            onClick={() => onPick({ kind, shiftId: null, breakStart: null })}>
            {DAY_KIND_LABELS[kind].name}
          </Button>
        ))}
      </div>
    </>
  );
}
