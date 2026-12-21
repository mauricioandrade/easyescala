import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { createCompany, type CreateCompanyRequest } from "@/services/platformCompanyService";
import type { CompanyDetail } from "@/types/platform";
import { PLATFORM_COMPANIES_KEY } from "./usePlatformCompanies";

export function useCreateCompany(): UseMutationResult<CompanyDetail, Error, CreateCompanyRequest> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: createCompany,
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: PLATFORM_COMPANIES_KEY }),
  });
}
