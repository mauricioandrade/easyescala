import { toast } from "sonner";
import { useReloadSchedule, useScheduleEdit } from "@/hooks/useScheduleEdit";
import type { Versioned } from "@/services/apiClient";
import type { DayValue, ScheduleGrid } from "@/types/scheduleGrid";
import { toChanges } from "@/utils/dayChanges";
import { daysCount, type SelectedDay } from "@/utils/gridSelection";
import { BreakPicker } from "./BreakPicker";
import { DayValuePicker } from "./DayValuePicker";
import { EditProblem } from "./EditProblem";
import { PickerDialog } from "./PickerDialog";

type CellPickerProps = { schedule: Versioned<ScheduleGrid>; days: SelectedDay[]; onClose: () => void };

export function CellPicker({ schedule, days, onClose }: CellPickerProps) {
  const edit = useScheduleEdit(schedule);
  const reload = useReloadSchedule(schedule);
  const free = days.filter(({ cell }) => !cell.locked);
  const apply = (value: DayValue) => edit.mutate(toChanges(free, value), {
    onSuccess: () => {
      toast.success(`Escala alterada: ${daysCount(free.length)}.`);
      onClose();
    },
  });
  return (
    <PickerDialog freeCount={free.length} lockedCount={days.length - free.length} onClose={onClose}>
      <EditProblem error={edit.error} grid={schedule.data} onReload={() => { reload(); edit.reset(); }} />
      {free.length > 0 && (
        <>
          <DayValuePicker shifts={schedule.data.shifts} isPending={edit.isPending} onPick={apply} />
          <BreakPicker days={free} isPending={edit.isPending} onPick={apply} />
        </>
      )}
    </PickerDialog>
  );
}
