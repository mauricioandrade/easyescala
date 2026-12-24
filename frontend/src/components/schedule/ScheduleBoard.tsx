import { useState } from "react";
import { useGridSelection } from "@/hooks/useGridSelection";
import { useProblemNavigation } from "@/hooks/useProblemNavigation";
import type { Versioned } from "@/services/apiClient";
import type { ScheduleGrid as Grid } from "@/types/scheduleGrid";
import { EditableSchedule } from "./EditableSchedule";
import { ScheduleGrid } from "./ScheduleGrid";
import { ScheduleLegend } from "./ScheduleLegend";
import { ScheduleStatusLine } from "./ScheduleStatusLine";
import { ViolationPanel } from "./ViolationPanel";

export function ScheduleBoard({ schedule }: { schedule: Versioned<Grid> }) {
  const grid = schedule.data;
  const isDraft = grid.status === "DRAFT";
  const [isPicking, setIsPicking] = useState(false);
  const selection = useGridSelection({ rows: grid.rows.length, cols: grid.days.length }, () => setIsPicking(true));
  const { boardRef, goToProblem } = useProblemNavigation(grid, isDraft ? selection.select : undefined);
  return (
    <div ref={boardRef} className="grid min-w-0 gap-4">
      <ScheduleStatusLine schedule={schedule} />
      {isDraft
        ? <EditableSchedule schedule={schedule} selection={selection} isPicking={isPicking}
          onPicked={() => setIsPicking(false)} />
        : <ScheduleGrid grid={grid} />}
      <ScheduleLegend grid={grid} />
      <ViolationPanel grid={grid} onGoTo={goToProblem} />
    </div>
  );
}
