import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import type { Versioned } from "@/services/apiClient";
import { editDays, regenerateSchedule } from "@/services/scheduleService";
import type { DayChange, ScheduleGrid, ScheduleRef } from "@/types/scheduleGrid";
import { scheduleKey } from "./useSchedule";

type VersionedGrid = Versioned<ScheduleGrid>;

export function scheduleRefOf(schedule: VersionedGrid): ScheduleRef {
  return { departmentId: schedule.data.department.id, month: schedule.data.month };
}

function useScheduleMutation<TVariables>(
  ref: ScheduleRef, mutationFn: (variables: TVariables) => Promise<VersionedGrid>,
): UseMutationResult<VersionedGrid, Error, TVariables> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: (saved) => queryClient.setQueryData(scheduleKey(ref), saved),
  });
}

export function useScheduleEdit(schedule: VersionedGrid): UseMutationResult<VersionedGrid, Error, DayChange[]> {
  const ref = scheduleRefOf(schedule);
  return useScheduleMutation(ref, (changes: DayChange[]) => editDays(ref, changes, schedule.etag ?? ""));
}

export function useRegenerateSchedule(schedule: VersionedGrid): UseMutationResult<VersionedGrid, Error, string[]> {
  const ref = scheduleRefOf(schedule);
  return useScheduleMutation(ref, (employeeIds: string[]) =>
    regenerateSchedule(ref, employeeIds, schedule.etag ?? ""));
}

export function useReloadSchedule(schedule: VersionedGrid): () => void {
  const queryClient = useQueryClient();
  return () => void queryClient.invalidateQueries({ queryKey: scheduleKey(scheduleRefOf(schedule)) });
}
