import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import { getCompany, listSubscriptionHistory, resendAdminInvitation } from "@/services/platformCompanyService";
import type { Page } from "@/types/page";
import type { AdminInvitationInfo, SubscriptionChange, VersionedCompany } from "@/types/platform";

export function platformCompanyKey(id: string): readonly unknown[] {
  return ["platform-company", id];
}

export function subscriptionHistoryKey(id: string): readonly unknown[] {
  return ["platform-company", id, "history"];
}

export function usePlatformCompany(id: string): UseQueryResult<VersionedCompany> {
  return useQuery({ queryKey: platformCompanyKey(id), queryFn: () => getCompany(id) });
}

export function useSubscriptionHistory(id: string, page: number): UseQueryResult<Page<SubscriptionChange>> {
  return useQuery({
    queryKey: [...subscriptionHistoryKey(id), page],
    queryFn: () => listSubscriptionHistory(id, page),
    placeholderData: keepPreviousData,
  });
}

export function useResendAdminInvitation(id: string): UseMutationResult<AdminInvitationInfo, Error, void> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: () => resendAdminInvitation(id),
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: platformCompanyKey(id) }),
  });
}
