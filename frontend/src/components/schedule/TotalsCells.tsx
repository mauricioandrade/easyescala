import type { GridTotals } from "@/types/scheduleGrid";
import { hoursLabel } from "@/utils/scheduleMonth";

const TOTAL_CLASS = "border-b border-l px-2 text-right whitespace-nowrap";

type TotalsCellsProps = { totals: GridTotals; holidayBalance: number };

export function TotalsCells({ totals, holidayBalance }: TotalsCellsProps) {
  return (
    <>
      {totals.weeks.map(({ start, minutes }) => (
        <td key={start} role="gridcell" className={TOTAL_CLASS}>{hoursLabel(minutes)}</td>
      ))}
      <td role="gridcell" className={`${TOTAL_CLASS} font-medium`}>{hoursLabel(totals.monthMinutes)}</td>
      <td role="gridcell" className={TOTAL_CLASS}>{hoursLabel(totals.nightMinutes)}</td>
      <td role="gridcell" className={TOTAL_CLASS}>{holidayBalance}</td>
    </>
  );
}
