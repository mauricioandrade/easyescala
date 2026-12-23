import { keepPreviousData, useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import { listMembers, type MemberRole, updateMemberStatus } from "@/services/memberService";
import type { Member, MemberStatus } from "@/types/admin";
import type { Page } from "@/types/page";
import { INVITATIONS_KEY } from "./useInvitations";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

export const MEMBERS_KEY = ["members"] as const;

export type MemberStatusChange = { id: string; status: MemberStatus };

export function useMembers(page: number, role: MemberRole = "COMPANY_ADMIN"): UseQueryResult<Page<Member>> {
  return useQuery({
    queryKey: [...MEMBERS_KEY, role, page],
    queryFn: () => listMembers(role, page),
    staleTime: SHARED_DATA_STALE_TIME_MS,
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
