import { keepPreviousData, useQuery, type UseQueryResult } from "@tanstack/react-query";
import { listCompanies } from "@/services/platformCompanyService";
import type { Page } from "@/types/page";
import type { CompanyFilter, CompanySummary } from "@/types/platform";

export const PLATFORM_COMPANIES_KEY = ["platform-companies"] as const;

export function usePlatformCompanies(filter: CompanyFilter): UseQueryResult<Page<CompanySummary>> {
  return useQuery({
    queryKey: [...PLATFORM_COMPANIES_KEY, filter],
    queryFn: () => listCompanies(filter),
    placeholderData: keepPreviousData,
  });
}
