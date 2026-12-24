import { Flag } from "lucide-react";
import { cn } from "@/lib/utils";
import type { GridDay } from "@/types/scheduleGrid";
import { dayNumber, longDate, weekdayLabel } from "@/utils/scheduleMonth";

export function DayHeader({ day }: { day: GridDay }) {
  const isSpecial = day.dayType === "SUNDAY" || day.dayType === "HOLIDAY";
  const holiday = day.holidayName ? `, feriado: ${day.holidayName}` : "";
  return (
    <th scope="col" aria-label={`${longDate(day.date)}${holiday}`} title={day.holidayName ?? undefined}
      className={cn("sticky top-0 z-10 min-w-9 border-b bg-background px-1 py-1.5 text-center font-normal",
        isSpecial && "bg-muted font-semibold")}>
      <span className="block text-xs text-muted-foreground">{weekdayLabel(day.date)}</span>
      <span className="inline-flex items-center gap-0.5">
        {dayNumber(day.date)}
        {day.holidayName && <Flag aria-hidden="true" className="size-3" />}
      </span>
    </th>
  );
}
