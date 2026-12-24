import { useState } from "react";
import { useGridSelection } from "@/hooks/useGridSelection";
import type { Versioned } from "@/services/apiClient";
import type { ScheduleGrid as Grid } from "@/types/scheduleGrid";
import { selectedDays } from "@/utils/gridSelection";
import { CellPicker } from "./CellPicker";
import { HolidayQueues } from "./HolidayQueues";
import { RegenerateDialog } from "./RegenerateDialog";
import { ScheduleGrid } from "./ScheduleGrid";
import { SelectionBar } from "./SelectionBar";

export function EditableSchedule({ schedule }: { schedule: Versioned<Grid> }) {
  const grid = schedule.data;
  const [isPicking, setIsPicking] = useState(false);
  const openPicker = () => setIsPicking(true);
  const selection = useGridSelection({ rows: grid.rows.length, cols: grid.days.length }, openPicker);
  const days = selectedDays(grid, selection.area);
  return (
    <div className="grid min-w-0 gap-3">
      <div className="flex flex-wrap items-center justify-between gap-2">
        <SelectionBar count={days.length} onChange={openPicker} onClear={selection.clear} />
        <div className="flex flex-wrap gap-2">
          <HolidayQueues schedule={schedule} />
          <RegenerateDialog schedule={schedule} />
        </div>
      </div>
      <ScheduleGrid grid={grid} selection={selection} />
      {isPicking && <CellPicker schedule={schedule} days={days} onClose={() => setIsPicking(false)} />}
    </div>
  );
}
