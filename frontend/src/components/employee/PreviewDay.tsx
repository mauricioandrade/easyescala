import { cn } from "@/lib/utils";
import type { GridCell } from "@/types/scheduleGrid";
import { cellCode, cellLabel } from "@/utils/scheduleCells";
import { shortDate, weekdayLabel } from "@/utils/scheduleMonth";
import { cellTone, type TonedShift } from "@/utils/scheduleTones";

export function PreviewDay({ day, shift }: { day: GridCell; shift?: TonedShift }) {
  return (
    <li className="text-center text-xs">
      <span className="sr-only">{cellLabel(day, shift)}</span>
      <span aria-hidden="true">
        <span className="block text-muted-foreground">{weekdayLabel(day.date)}</span>
        <span className="block tabular-nums">{shortDate(day.date)}</span>
        <span className={cn("flex h-7 items-center justify-center rounded-sm font-medium", cellTone(day, shift))}>
          {cellCode(day, shift)}
        </span>
      </span>
    </li>
  );
}
