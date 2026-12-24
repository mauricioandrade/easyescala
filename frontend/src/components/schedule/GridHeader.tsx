import type { GridDay, GridTotals } from "@/types/scheduleGrid";
import { shortDate } from "@/utils/scheduleMonth";
import { DayHeader } from "./DayHeader";

const TOTAL_CLASS = "sticky top-0 z-10 border-b border-l bg-background px-2 text-right font-medium whitespace-nowrap";

type GridHeaderProps = { days: GridDay[]; weeks: GridTotals["weeks"] };

export function GridHeader({ days, weeks }: GridHeaderProps) {
  return (
    <thead>
      <tr>
        <th scope="col" className="sticky top-0 left-0 z-20 border-r border-b bg-background px-2 text-left
          font-medium sm:min-w-40 sm:px-3">Funcionário</th>
        {days.map((day) => <DayHeader key={day.date} day={day} />)}
        {weeks.map(({ start }) => (
          <th key={start} scope="col" className={TOTAL_CLASS}>
            <span className="block text-xs font-normal text-muted-foreground">semana</span>{shortDate(start)}
          </th>
        ))}
        <th scope="col" className={TOTAL_CLASS}>Mês</th>
        <th scope="col" className={TOTAL_CLASS}>Noturnas</th>
        <th scope="col" className={TOTAL_CLASS}>Folgas de feriado</th>
      </tr>
    </thead>
  );
}
