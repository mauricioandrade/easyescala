import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import {
  createInvitation, listInvitations, type NewInvitation, resendInvitation, revokeInvitation,
} from "@/services/invitationService";
import type { Invitation } from "@/types/admin";
import type { Page } from "@/types/page";

export const INVITATIONS_KEY = ["invitations"] as const;

export function useInvitations(page: number): UseQueryResult<Page<Invitation>> {
  return useQuery({
    queryKey: [...INVITATIONS_KEY, page],
    queryFn: () => listInvitations(page),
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
