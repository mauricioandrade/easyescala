import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import { createShift, listShifts, updateShift } from "@/services/shiftService";
import type { Shift, ShiftInput } from "@/types/schedule";
import type { ArchiveStatus } from "@/types/structure";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

export const SHIFTS_KEY = ["shifts"] as const;

export type ShiftChange = { shift?: Shift; input: ShiftInput };

export function useShifts(status: ArchiveStatus): UseQueryResult<Shift[]> {
  return useQuery({
    queryKey: [...SHIFTS_KEY, status], queryFn: () => listShifts(status), staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}

export function useShiftMutation<TVariables>(
  mutationFn: (variables: TVariables) => Promise<Shift>,
): UseMutationResult<Shift, Error, TVariables> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: SHIFTS_KEY }),
  });
}

export function useSaveShift(): UseMutationResult<Shift, Error, ShiftChange> {
  return useShiftMutation(({ shift, input }: ShiftChange) => (shift ? updateShift(shift, input) : createShift(input)));
}
