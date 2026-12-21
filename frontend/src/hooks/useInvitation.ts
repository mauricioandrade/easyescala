import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { getInvitationPreview } from "@/services/invitationService";
import type { InvitationPreview } from "@/types/invitation";

export function useInvitation(token: string): UseQueryResult<InvitationPreview> {
  return useQuery({
    queryKey: ["invitation", token],
    queryFn: () => getInvitationPreview(token),
    retry: false,
    staleTime: Infinity,
  });
}
