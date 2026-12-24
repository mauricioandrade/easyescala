import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { getHolidayQueue } from "@/services/scheduleService";
import type { HolidayQueue, ScheduleRef } from "@/types/scheduleGrid";

/** Never served from the cache: each edit of the schedule may change the order. */
export function useHolidayQueue(ref: ScheduleRef, date: string): UseQueryResult<HolidayQueue> {
  return useQuery({
    queryKey: ["holiday-queue", ref.departmentId, ref.month, date],
    queryFn: () => getHolidayQueue(ref, date),
    staleTime: 0,
    gcTime: 0,
  });
}
