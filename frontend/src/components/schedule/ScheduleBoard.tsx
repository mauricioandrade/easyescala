import type { ScheduleGrid as Grid } from "@/types/scheduleGrid";
import { ScheduleGrid } from "./ScheduleGrid";
import { ScheduleLegend } from "./ScheduleLegend";
import { ScheduleStatusLine } from "./ScheduleStatusLine";
import { ViolationPanel } from "./ViolationPanel";

export function ScheduleBoard({ grid }: { grid: Grid }) {
  return (
    <div className="grid min-w-0 gap-4">
      <ScheduleStatusLine grid={grid} />
      <ScheduleGrid grid={grid} />
      <ScheduleLegend grid={grid} />
      <ViolationPanel grid={grid} />
    </div>
  );
}
