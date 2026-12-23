import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import {
  createInvitation, type InvitedRole, listInvitations, type NewInvitation, resendInvitation, revokeInvitation,
} from "@/services/invitationService";
import type { Invitation } from "@/types/admin";
import type { Page } from "@/types/page";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

export const INVITATIONS_KEY = ["invitations"] as const;

export function useInvitations(
  page: number,
  role: InvitedRole = "COMPANY_ADMIN",
): UseQueryResult<Page<Invitation>> {
  return useQuery({
    queryKey: [...INVITATIONS_KEY, role, page],
    staleTime: SHARED_DATA_STALE_TIME_MS,
    queryFn: () => listInvitations(role, page),
    placeholderData: keepPreviousData,
  });
}

function useInvitationMutation<TData, TVariables>(
  mutationFn: (variables: TVariables) => Promise<TData>,
): UseMutationResult<TData, Error, TVariables> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn,
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: INVITATIONS_KEY }),
  });
}

export function useCreateInvitation(): UseMutationResult<Invitation, Error, NewInvitation> {
  return useInvitationMutation(createInvitation);
}

export function useResendInvitation(): UseMutationResult<Invitation, Error, string> {
  return useInvitationMutation(resendInvitation);
}

export function useRevokeInvitation(): UseMutationResult<void, Error, string> {
  return useInvitationMutation(revokeInvitation);
}
