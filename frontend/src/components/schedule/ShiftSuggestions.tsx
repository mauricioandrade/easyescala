import type { HolidayQueue, ScheduleGrid } from "@/types/scheduleGrid";

export function ShiftSuggestions({ queue, grid }: { queue: HolidayQueue; grid: ScheduleGrid }) {
  const names = new Map(queue.order.map(({ employeeId, name }) => [employeeId, name]));
  const shifts = new Map(grid.shifts.map(({ id, name }) => [id, name]));
  return (
    <ul aria-label="Sugestão por turno" className="grid gap-1">
      {queue.byShift.filter(({ needed }) => needed > 0).map(({ shiftId, needed, suggested }) => (
        <li key={shiftId}>
          <span className="font-medium">{shifts.get(shiftId) ?? "Turno"}:</span>{" "}
          {suggested.map((id) => names.get(id)).join(", ") || "ninguém"}
          {suggested.length < needed && <span> ({missingLabel(needed - suggested.length)})</span>}
        </li>
      ))}
    </ul>
  );
}

function missingLabel(count: number): string {
  return count === 1 ? "falta 1" : `faltam ${count}`;
}
