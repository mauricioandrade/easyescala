import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import { toast } from "sonner";
import { createKnownWarning, listKnownWarnings, revokeKnownWarning } from "@/services/knownWarningService";
import type { KnownWarning, KnownWarningInput } from "@/types/scheduleGrid";
import { errorMessage } from "@/utils/apiErrors";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";
import { SCHEDULES_KEY } from "./useSchedule";

const KNOWN_WARNINGS_KEY = "known-warnings";

export function useKnownWarnings(departmentId: string): UseQueryResult<KnownWarning[]> {
  return useQuery({
    queryKey: [KNOWN_WARNINGS_KEY, departmentId],
    queryFn: () => listKnownWarnings(departmentId),
    staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}

/** A known warning changes which problems every schedule asks to confirm, so the open schedule is loaded again. */
function useKnownWarningMutation<TVariables, TResult>(
  mutationFn: (variables: TVariables) => Promise<TResult>, success: string,
): UseMutationResult<TResult, Error, TVariables> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: async () => {
      toast.success(success);
      await Promise.all([[KNOWN_WARNINGS_KEY], [SCHEDULES_KEY]].map((queryKey) =>
        queryClient.invalidateQueries({ queryKey })));
    },
  });
}

export function useCreateKnownWarning(): UseMutationResult<{ id: string }, Error, KnownWarningInput> {
  return useKnownWarningMutation(createKnownWarning, "Aviso marcado como conhecido.");
}

export function useRevokeKnownWarning(): { isPending: boolean; revoke: (id: string) => void } {
  const mutation = useKnownWarningMutation(revokeKnownWarning, "O aviso volta a pedir confirmação.");
  const onError = (error: Error) => toast.error(errorMessage(error));
  return { isPending: mutation.isPending, revoke: (id) => mutation.mutate(id, { onError }) };
}
