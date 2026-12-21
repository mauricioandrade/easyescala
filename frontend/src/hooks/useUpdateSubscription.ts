import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { updateSubscription, type UpdateSubscriptionRequest } from "@/services/platformCompanyService";
import type { VersionedCompany } from "@/types/platform";
import { platformCompanyKey, subscriptionHistoryKey } from "./usePlatformCompany";
import { PLATFORM_COMPANIES_KEY } from "./usePlatformCompanies";

export type SubscriptionUpdate = { etag: string; body: UpdateSubscriptionRequest };

export function useUpdateSubscription(id: string): UseMutationResult<VersionedCompany, Error, SubscriptionUpdate> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (update: SubscriptionUpdate) => updateSubscription(id, update),
    onSuccess: (company) => {
      queryClient.setQueryData(platformCompanyKey(id), company);
      void queryClient.invalidateQueries({ queryKey: subscriptionHistoryKey(id) });
      void queryClient.invalidateQueries({ queryKey: PLATFORM_COMPANIES_KEY });
    },
  });
}
