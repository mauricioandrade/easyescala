import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import { createPattern, listPatterns, listPatternTemplates, updatePattern } from "@/services/patternService";
import type { PatternTemplate, SchedulePattern, SchedulePatternInput } from "@/types/schedule";
import type { ArchiveStatus } from "@/types/structure";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

export const PATTERNS_KEY = ["schedule-patterns"] as const;
const TEMPLATES_KEY = ["schedule-pattern-templates"] as const;

export type PatternChange = { pattern?: SchedulePattern; input: SchedulePatternInput };

export function usePatterns(status: ArchiveStatus): UseQueryResult<SchedulePattern[]> {
  return useQuery({
    queryKey: [...PATTERNS_KEY, status], queryFn: () => listPatterns(status), staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}

export function usePatternTemplates(): UseQueryResult<PatternTemplate[]> {
  return useQuery({ queryKey: TEMPLATES_KEY, queryFn: listPatternTemplates, staleTime: Infinity });
}

export function usePatternMutation<TVariables>(
  mutationFn: (variables: TVariables) => Promise<SchedulePattern>,
): UseMutationResult<SchedulePattern, Error, TVariables> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: PATTERNS_KEY }),
  });
}

export function useSavePattern(): UseMutationResult<SchedulePattern, Error, PatternChange> {
  return usePatternMutation(({ pattern, input }: PatternChange) =>
    pattern ? updatePattern(pattern, input) : createPattern(input));
}
