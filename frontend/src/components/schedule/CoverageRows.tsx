import type { ScheduleGrid } from "@/types/scheduleGrid";
import { CoverageRow } from "./CoverageRow";

export function CoverageRows({ grid }: { grid: ScheduleGrid }) {
  const covered = grid.shifts.filter((shift) => grid.coverage.some(({ shiftId }) => shiftId === shift.id));
  return (
    <tfoot>
      {covered.map((shift) => (
        <CoverageRow key={shift.id} shift={shift} days={grid.days}
          coverage={grid.coverage.filter(({ shiftId }) => shiftId === shift.id)} />
      ))}
    </tfoot>
  );
}
