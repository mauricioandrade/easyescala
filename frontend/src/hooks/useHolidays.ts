import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import { createHoliday, deleteHoliday, listHolidays } from "@/services/holidayService";
import type { Holiday, HolidayInput } from "@/types/schedule";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

export const HOLIDAYS_KEY = ["holidays"] as const;

export function useHolidays(establishmentId: string, year: number): UseQueryResult<Holiday[]> {
  return useQuery({
    queryKey: [...HOLIDAYS_KEY, establishmentId, year],
    queryFn: () => listHolidays(establishmentId, year),
    staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}

function useHolidayMutation<TData, TVariables>(
  mutationFn: (variables: TVariables) => Promise<TData>,
): UseMutationResult<TData, Error, TVariables> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: HOLIDAYS_KEY }),
  });
}

export function useCreateHoliday(): UseMutationResult<Holiday, Error, HolidayInput> {
  return useHolidayMutation(createHoliday);
}

export function useDeleteHoliday(): UseMutationResult<void, Error, string> {
  return useHolidayMutation(deleteHoliday);
}
