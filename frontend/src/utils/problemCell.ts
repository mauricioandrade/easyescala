import type { ScheduleGrid, Violation } from "@/types/scheduleGrid";
import type { Position } from "./gridSelection";

export type ProblemPlace = { employeeId: string | null; shiftId: string | null; dates: string[] };
export type ProblemCell = { kind: "day"; position: Position } | { kind: "coverage"; shiftId: string; col: number };

export function problemPlace({ employeeId, facts, dates }: Violation): ProblemPlace {
  return { employeeId, shiftId: typeof facts.shiftId === "string" ? facts.shiftId : null, dates };
}

/** The first day of the problem that is in the grid: dates of the previous month have no cell. */
export function problemCell(grid: ScheduleGrid, { employeeId, shiftId, dates }: ProblemPlace): ProblemCell | null {
  const col = grid.days.findIndex(({ date }) => dates.includes(date));
  if (col === -1) return null;
  const row = grid.rows.findIndex((candidate) => candidate.employeeId === employeeId);
  if (row !== -1) return { kind: "day", position: { row, col } };
  return shiftId ? { kind: "coverage", shiftId, col } : null;
}
