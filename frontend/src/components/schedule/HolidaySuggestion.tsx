import { useState } from "react";
import { Button } from "@/components/ui/button";
import { useReloadSchedule, useScheduleEdit } from "@/hooks/useScheduleEdit";
import type { Versioned } from "@/services/apiClient";
import type { HolidayQueue, ScheduleGrid } from "@/types/scheduleGrid";
import { queueChanges } from "@/utils/holidayQueueChanges";
import { CheckboxToggle } from "../schedule-setup/CheckboxToggle";
import { EditProblem } from "./EditProblem";
import { ShiftSuggestions } from "./ShiftSuggestions";

type HolidaySuggestionProps = { schedule: Versioned<ScheduleGrid>; queue: HolidayQueue; onDone: () => void };

export function HolidaySuggestion({ schedule, queue, onDone }: HolidaySuggestionProps) {
  const [othersRest, setOthersRest] = useState(true);
  const edit = useScheduleEdit(schedule);
  const reload = useReloadSchedule(schedule);
  const { toWork, toRest } = queueChanges(schedule.data, queue);
  const changes = othersRest ? [...toWork, ...toRest] : toWork;
  const names = schedule.data.rows.filter(({ employeeId }) => toRest.some((day) => day.employeeId === employeeId))
    .map(({ name }) => name).join(", ");
  if (queue.byShift.every(({ suggested }) => suggested.length === 0)) {
    return <p>Sem sugestão por turno: a cobertura mínima de feriado deste setor ainda não foi definida.</p>;
  }
  return (
    <div className="grid gap-3 border-t pt-3">
      <EditProblem error={edit.error} grid={schedule.data} onReload={() => { reload(); edit.reset(); }} />
      <ShiftSuggestions queue={queue} grid={schedule.data} />
      {names && <CheckboxToggle label={`Dar folga a quem sai do feriado: ${names}`} checked={othersRest}
        onChange={setOthersRest} />}
      {changes.length === 0 && <p role="status">A escala já segue a sugestão.</p>}
      <Button disabled={changes.length === 0 || edit.isPending}
        onClick={() => edit.mutate(changes, { onSuccess: onDone })}>
        {edit.isPending ? "Aplicando…" : "Aplicar sugestão"}
      </Button>
    </div>
  );
}
