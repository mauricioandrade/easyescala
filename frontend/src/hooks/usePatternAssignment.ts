import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import { assignPattern, listPatternAssignments, previewAssignment } from "@/services/patternAssignmentService";
import type { AssignmentPreview, PatternAssignment, PatternAssignmentInput } from "@/types/employeeSchedule";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

function assignmentsKey(employeeId: string): string[] {
  return ["pattern-assignments", employeeId];
}

export function usePatternAssignments(employeeId: string): UseQueryResult<PatternAssignment[]> {
  return useQuery({
    queryKey: assignmentsKey(employeeId),
    queryFn: () => listPatternAssignments(employeeId),
    staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}

export function useAssignPattern(employeeId: string):
  UseMutationResult<PatternAssignment, Error, PatternAssignmentInput> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (input: PatternAssignmentInput) => assignPattern(employeeId, input),
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: assignmentsKey(employeeId) }),
  });
}

export function usePreviewAssignment(employeeId: string):
  UseMutationResult<AssignmentPreview, Error, PatternAssignmentInput> {
  return useMutation({ mutationFn: (input: PatternAssignmentInput) => previewAssignment(employeeId, input) });
}
