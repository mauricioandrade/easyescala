import type { DayChange, GridRow, HolidayQueue, ScheduleGrid } from "@/types/scheduleGrid";

export type QueueChanges = { toWork: DayChange[]; toRest: DayChange[] };

/** What the grid needs to follow the suggestion. Only shifts with someone suggested are touched. */
export function queueChanges(grid: ScheduleGrid, queue: HolidayQueue): QueueChanges {
  const shiftOf = new Map(queue.byShift.flatMap(({ shiftId, suggested }) =>
    suggested.map((employeeId) => [employeeId, shiftId] as const)));
  const covered = new Set(shiftOf.values());
  const toWork: DayChange[] = [];
  const toRest: DayChange[] = [];
  for (const row of grid.rows) {
    const day = { employeeId: row.employeeId, date: queue.date, breakStart: null };
    const current = workingShift(row, queue.date);
    const shiftId = shiftOf.get(row.employeeId);
    if (shiftId && shiftId !== current) toWork.push({ ...day, kind: "WORK", shiftId });
    if (!shiftId && current && covered.has(current)) toRest.push({ ...day, kind: "REST", shiftId: null });
  }
  return { toWork, toRest };
}

function workingShift(row: GridRow, date: string): string | null {
  const cell = row.cells.find((candidate) => candidate.date === date);
  return cell && !cell.locked && cell.kind === "WORK" ? cell.shiftId : null;
}
