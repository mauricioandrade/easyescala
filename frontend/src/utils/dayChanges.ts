import type { Shift } from "@/types/schedule";
import type { DayChange, DayValue } from "@/types/scheduleGrid";
import type { SelectedDay } from "./gridSelection";

export function toChanges(days: SelectedDay[], value: DayValue): DayChange[] {
  return days.map(({ employeeId, cell }) => ({ employeeId, date: cell.date, ...value }));
}

/** The shift whose break can be moved: the one that every selected day has, if it has break times. */
export function breakShift(days: SelectedDay[], shifts: Shift[]): Shift | undefined {
  const [first] = days;
  if (!first || days.some(({ cell }) => cell.kind !== "WORK" || cell.shiftId !== first.cell.shiftId)) return undefined;
  return shifts.find(({ id, breakSlots }) => id === first.cell.shiftId && breakSlots.length > 0);
}
