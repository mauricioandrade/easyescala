import type { GridCoverage, GridDay, ShiftRef } from "@/types/scheduleGrid";
import { CoverageCell } from "./CoverageCell";

type CoverageRowProps = { shift: ShiftRef; days: GridDay[]; coverage: GridCoverage[] };

export function CoverageRow({ shift, days, coverage }: CoverageRowProps) {
  const byDate = new Map(coverage.map((item) => [item.date, item]));
  return (
    <tr>
      <th scope="row" className="sticky left-0 z-10 max-w-32 border-r bg-muted px-2 py-1 text-left font-medium
        sm:max-w-52 sm:px-3">
        Pessoas em {shift.name}
      </th>
      {days.map(({ date }, col) => (
        <CoverageCell key={date} date={date} shiftId={shift.id} col={col} coverage={byDate.get(date)} />
      ))}
    </tr>
  );
}
