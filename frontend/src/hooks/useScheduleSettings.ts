import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import type { Versioned } from "@/services/apiClient";
import { getScheduleSettings, saveScheduleSettings } from "@/services/scheduleSettingsService";
import type { ScheduleSettings } from "@/types/schedule";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

export const SCHEDULE_SETTINGS_KEY = ["schedule-settings"] as const;

export type SettingsChange = { settings: ScheduleSettings; etag: string };

export function useScheduleSettings(): UseQueryResult<Versioned<ScheduleSettings>> {
  return useQuery({
    queryKey: SCHEDULE_SETTINGS_KEY, queryFn: getScheduleSettings, staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}

export function useSaveScheduleSettings(): UseMutationResult<Versioned<ScheduleSettings>, Error, SettingsChange> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ settings, etag }: SettingsChange) => saveScheduleSettings(settings, etag),
    onSuccess: (saved) => queryClient.setQueryData(SCHEDULE_SETTINGS_KEY, saved),
  });
}
