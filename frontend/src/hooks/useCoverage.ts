import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import type { Versioned } from "@/services/apiClient";
import { getCoverage, saveCoverage } from "@/services/coverageService";
import type { CoverageRequirement } from "@/types/schedule";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

type Coverage = Versioned<CoverageRequirement[]>;

export type CoverageChange = { requirements: CoverageRequirement[]; etag: string };

function coverageKey(departmentId: string): string[] {
  return ["coverage", departmentId];
}

export function useCoverage(departmentId: string): UseQueryResult<Coverage> {
  return useQuery({
    queryKey: coverageKey(departmentId),
    queryFn: () => getCoverage(departmentId),
    staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}

export function useSaveCoverage(departmentId: string): UseMutationResult<Coverage, Error, CoverageChange> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ requirements, etag }: CoverageChange) => saveCoverage(departmentId, requirements, etag),
    onSuccess: (saved) => queryClient.setQueryData(coverageKey(departmentId), saved),
  });
}
