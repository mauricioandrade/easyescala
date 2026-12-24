import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import { getHolidayBalance, saveHolidayOpening } from "@/services/holidayBalanceService";
import type { HolidayBalance, HolidayOpening } from "@/types/employeeSchedule";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

function balanceKey(employeeId: string): string[] {
  return ["holiday-balance", employeeId];
}

export function useHolidayBalance(employeeId: string): UseQueryResult<HolidayBalance> {
  return useQuery({
    queryKey: balanceKey(employeeId),
    queryFn: () => getHolidayBalance(employeeId),
    staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}

export function useSaveHolidayOpening(employeeId: string): UseMutationResult<HolidayBalance, Error, HolidayOpening> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (opening: HolidayOpening) => saveHolidayOpening(employeeId, opening),
    onSuccess: (balance) => queryClient.setQueryData(balanceKey(employeeId), balance),
  });
}
