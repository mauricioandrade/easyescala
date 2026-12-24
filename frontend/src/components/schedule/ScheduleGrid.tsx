import type { ScheduleGrid as Grid } from "@/types/scheduleGrid";
import { marksByCell } from "@/utils/scheduleCells";
import { monthLabel } from "@/utils/scheduleMonth";
import { toneShifts } from "@/utils/scheduleTones";
import { CoverageRow } from "./CoverageRow";
import { GridHeader } from "./GridHeader";
import { GridRow } from "./GridRow";

export function ScheduleGrid({ grid }: { grid: Grid }) {
  const marks = marksByCell(grid.violations);
  const shifts = new Map(toneShifts(grid.shifts).map((shift) => [shift.id, shift]));
  const label = `Escala de ${grid.department.name}, ${monthLabel(grid.month)}`;
  const covered = grid.shifts.filter((shift) => grid.coverage.some(({ shiftId }) => shiftId === shift.id));
  return (
    <div role="region" aria-label={`${label} (role para o lado)`} tabIndex={0}
      className="max-h-[75svh] overflow-auto overscroll-x-contain rounded-lg border bg-background
        focus-visible:ring-3 focus-visible:ring-ring/50">
      <table role="grid" aria-label={label} aria-readonly="true"
        className="border-separate border-spacing-0 text-sm tabular-nums">
        <GridHeader days={grid.days} weeks={grid.rows[0]?.totals.weeks ?? []} />
        <tbody>
          {grid.rows.map((row) => <GridRow key={row.employeeId} row={row} shifts={shifts} marks={marks} />)}
        </tbody>
        <tfoot>
          {covered.map((shift) => (
            <CoverageRow key={shift.id} shift={shift} days={grid.days}
              coverage={grid.coverage.filter(({ shiftId }) => shiftId === shift.id)} />
          ))}
        </tfoot>
      </table>
    </div>
  );
}
