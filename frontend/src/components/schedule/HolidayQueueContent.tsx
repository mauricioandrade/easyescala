import { useHolidayQueue } from "@/hooks/useHolidayQueue";
import { scheduleRefOf } from "@/hooks/useScheduleEdit";
import type { Versioned } from "@/services/apiClient";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { QueryState } from "../QueryState";
import { HolidayOrder } from "./HolidayOrder";
import { HolidaySuggestion } from "./HolidaySuggestion";

type HolidayQueueContentProps = { schedule: Versioned<ScheduleGrid>; date: string; onDone: () => void };

export function HolidayQueueContent({ schedule, date, onDone }: HolidayQueueContentProps) {
  const queue = useHolidayQueue(scheduleRefOf(schedule), date);
  return (
    <QueryState isPending={queue.isPending} error={queue.error} isEmpty={queue.data?.order.length === 0}
      emptyMessage="Ninguém está disponível neste dia." onRetry={() => void queue.refetch()}>
      {queue.data && (
        <div className="grid max-h-[65svh] gap-4 overflow-y-auto overscroll-contain">
          <HolidayOrder order={queue.data.order} />
          <HolidaySuggestion schedule={schedule} queue={queue.data} onDone={onDone} />
        </div>
      )}
    </QueryState>
  );
}
