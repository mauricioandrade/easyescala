import { cn } from "@/lib/utils";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { DAY_KIND_LABELS } from "@/utils/scheduleCells";
import { toneShifts } from "@/utils/scheduleTones";
import { shortDate } from "@/utils/scheduleMonth";

export function ScheduleLegend({ grid }: { grid: ScheduleGrid }) {
  const kinds = Object.values(DAY_KIND_LABELS).filter(({ code }) => code !== "");
  const items = [...toneShifts(grid.shifts).map(({ id, code, name, tone }) => ({ key: id, code, name, tone })),
    ...kinds.map(({ code, name }) => ({ key: name, code, name, tone: "text-foreground" }))];
  const holidays = grid.days.filter(({ holidayName }) => holidayName);
  return (
    <div className="grid gap-1 text-sm text-muted-foreground">
      <ul aria-label="Legenda" className="flex flex-wrap gap-x-4 gap-y-1">
        {items.map(({ key, code, name, tone }) => (
          <li key={key}><span className={cn("rounded-sm px-1 font-medium", tone)}>{code}</span> {name}</li>
        ))}
        <li><span className="font-medium text-foreground">*</span> Abaixo do mínimo durante o café</li>
      </ul>
      {holidays.length > 0 && (
        <p>Feriados: {holidays.map(({ date, holidayName }) => `${shortDate(date)} ${holidayName}`).join(", ")}</p>
      )}
    </div>
  );
}
