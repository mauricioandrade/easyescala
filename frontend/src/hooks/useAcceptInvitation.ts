import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { acceptInvitation, type AcceptInvitationRequest } from "@/services/invitationService";
import type { Session } from "@/types/session";
import { SESSION_KEY } from "./useSession";

export function useAcceptInvitation(token: string): UseMutationResult<Session, Error, AcceptInvitationRequest> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: (request: AcceptInvitationRequest) => acceptInvitation(token, request),
    onSuccess: (session) => {
      queryClient.clear();
      queryClient.setQueryData(SESSION_KEY, session);
    },
  });
}
