import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import { listAdmins, updateMemberStatus } from "@/services/memberService";
import type { Member, MemberStatus } from "@/types/admin";
import type { Page } from "@/types/page";
import { INVITATIONS_KEY } from "./useInvitations";

export const MEMBERS_KEY = ["members"] as const;

export type MemberStatusChange = { id: string; status: MemberStatus };

export function useMembers(page: number): UseQueryResult<Page<Member>> {
  return useQuery({
    queryKey: [...MEMBERS_KEY, page],
    queryFn: () => listAdmins(page),
    placeholderData: keepPreviousData,
  });
}

export function useUpdateMemberStatus(): UseMutationResult<Member, Error, MemberStatusChange> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, status }: MemberStatusChange) => updateMemberStatus(id, status),
    onSuccess: () => {
      void queryClient.invalidateQueries({ queryKey: MEMBERS_KEY });
      void queryClient.invalidateQueries({ queryKey: INVITATIONS_KEY });
    },
  });
}
