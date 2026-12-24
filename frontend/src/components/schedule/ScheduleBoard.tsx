import type { Versioned } from "@/services/apiClient";
import type { ScheduleGrid as Grid } from "@/types/scheduleGrid";
import { EditableSchedule } from "./EditableSchedule";
import { ScheduleGrid } from "./ScheduleGrid";
import { ScheduleLegend } from "./ScheduleLegend";
import { ScheduleStatusLine } from "./ScheduleStatusLine";
import { ViolationPanel } from "./ViolationPanel";

export function ScheduleBoard({ schedule }: { schedule: Versioned<Grid> }) {
  const grid = schedule.data;
  return (
    <div className="grid min-w-0 gap-4">
      <ScheduleStatusLine schedule={schedule} />
      {grid.status === "DRAFT" ? <EditableSchedule schedule={schedule} /> : <ScheduleGrid grid={grid} />}
      <ScheduleLegend grid={grid} />
      <ViolationPanel grid={grid} />
    </div>
  );
}
