import type { Versioned } from "@/services/apiClient";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { HolidayQueueDialog } from "./HolidayQueueDialog";

export function HolidayQueues({ schedule }: { schedule: Versioned<ScheduleGrid> }) {
  return (
    <>
      {schedule.data.days.filter(({ holidayName }) => holidayName).map((day) => (
        <HolidayQueueDialog key={day.date} schedule={schedule} date={day.date} name={day.holidayName ?? ""} />
      ))}
    </>
  );
}
