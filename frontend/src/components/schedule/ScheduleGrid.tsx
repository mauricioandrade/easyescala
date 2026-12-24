import { useMemo } from "react";
import type { GridSelection } from "@/hooks/useGridSelection";
import type { ScheduleGrid as Grid } from "@/types/scheduleGrid";
import { marksByCell } from "@/utils/scheduleCells";
import { monthLabel } from "@/utils/scheduleMonth";
import { toneShifts } from "@/utils/scheduleTones";
import { CoverageRows } from "./CoverageRows";
import { GridHeader } from "./GridHeader";
import { GridRow } from "./GridRow";

export function ScheduleGrid({ grid, selection }: { grid: Grid; selection?: GridSelection }) {
  const marks = useMemo(() => marksByCell(grid.violations), [grid.violations]);
  const shifts = useMemo(() => new Map(toneShifts(grid.shifts).map((shift) => [shift.id, shift])), [grid.shifts]);
  const label = `Escala de ${grid.department.name}, ${monthLabel(grid.month)}`;
  return (
    <div role="region" aria-label={`${label} (role para o lado)`} tabIndex={selection ? undefined : 0}
      className="max-h-[75svh] overflow-auto overscroll-x-contain rounded-lg border bg-background
        focus-visible:ring-3 focus-visible:ring-ring/50">
      <table role="grid" aria-label={label} aria-readonly={!selection} aria-multiselectable={Boolean(selection)}
        onKeyDown={selection?.onKeyDown} onClick={selection?.onClick}
        className="border-separate border-spacing-0 text-sm tabular-nums">
        <GridHeader days={grid.days} weeks={grid.rows[0]?.totals.weeks ?? []} />
        <tbody>
          {grid.rows.map((row, index) => (
            <GridRow key={row.employeeId} row={row} index={index} shifts={shifts} marks={marks} selection={selection} />
          ))}
        </tbody>
        <CoverageRows grid={grid} />
      </table>
    </div>
  );
}
