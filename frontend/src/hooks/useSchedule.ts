import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import type { Versioned } from "@/services/apiClient";
import { generateSchedule, getSchedule } from "@/services/scheduleService";
import type { ScheduleGrid, ScheduleRef } from "@/types/scheduleGrid";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

type VersionedGrid = Versioned<ScheduleGrid>;

export const SCHEDULES_KEY = "schedules";

export function scheduleKey({ departmentId, month }: ScheduleRef): string[] {
  return [SCHEDULES_KEY, departmentId, month];
}

export function useSchedule(ref: ScheduleRef): UseQueryResult<VersionedGrid> {
  return useQuery({
    queryKey: scheduleKey(ref),
    queryFn: () => getSchedule(ref),
    staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}

export function useGenerateSchedule(ref: ScheduleRef): UseMutationResult<VersionedGrid, Error, void> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: () => generateSchedule(ref),
    onSuccess: (grid) => queryClient.setQueryData(scheduleKey(ref), grid),
  });
}
