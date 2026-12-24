import { useMutation, useQueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import type { Versioned } from "@/services/apiClient";
import { publishSchedule } from "@/services/scheduleService";
import { ApiError } from "@/types/apiError";
import type { ScheduleGrid, Violation } from "@/types/scheduleGrid";
import { refusedViolations } from "@/utils/refusedViolations";
import { scheduleKey } from "./useSchedule";
import { scheduleRefOf, useReloadSchedule } from "./useScheduleEdit";

type PublishState = {
  warnings: Violation[];
  isPending: boolean;
  error: Error | null;
  hasNewWarnings: boolean;
  publish: () => void;
  reset: () => void;
};

export function isNotAcknowledged(error: unknown): boolean {
  return error instanceof ApiError && error.hasType("warnings-not-acknowledged");
}

/** The warnings to confirm are the ones on screen plus any the server found when refusing the publication. */
function warningsToConfirm(grid: ScheduleGrid, error: Error | null): Violation[] {
  const pending = grid.violations.filter(({ severity, known }) => severity === "LEGAL_WARNING" && !known);
  const found = isNotAcknowledged(error) ? refusedViolations(error) : [];
  return [...new Map([...pending, ...found].map((violation) => [violation.key, violation])).values()];
}

export function usePublishSchedule(schedule: Versioned<ScheduleGrid>): PublishState {
  const queryClient = useQueryClient();
  const ref = scheduleRefOf(schedule);
  const reload = useReloadSchedule(schedule);
  const mutation = useMutation({
    mutationFn: (acknowledged: string[]) => publishSchedule(ref, acknowledged, schedule.etag ?? ""),
    onSuccess: (published) => {
      queryClient.setQueryData(scheduleKey(ref), published);
      toast.success("Escala publicada.");
    },
    onError: (error) => {
      if (isNotAcknowledged(error)) reload();
    },
  });
  const warnings = warningsToConfirm(schedule.data, mutation.error);
  return {
    warnings, isPending: mutation.isPending, error: mutation.error,
    hasNewWarnings: isNotAcknowledged(mutation.error),
    publish: () => mutation.mutate(warnings.map(({ key }) => key)),
    reset: mutation.reset,
  };
}
