import { useMutation, useQueryClient, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { updateMemberDepartments } from "@/services/memberService";
import type { Invitation, Member } from "@/types/admin";
import type { Page } from "@/types/page";
import { useInvitations } from "./useInvitations";
import { MEMBERS_KEY, useMembers } from "./useMembers";

const MANAGER_ROLE = "MANAGER";

export type ManagerDepartmentsChange = { id: string; departmentIds: string[] };

export function useManagers(page: number): UseQueryResult<Page<Member>> {
  return useMembers(page, MANAGER_ROLE);
}

export function useManagerInvitations(page: number): UseQueryResult<Page<Invitation>> {
  return useInvitations(page, MANAGER_ROLE);
}

export function useUpdateManagerDepartments(): UseMutationResult<Member, Error, ManagerDepartmentsChange> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: ({ id, departmentIds }: ManagerDepartmentsChange) => updateMemberDepartments(id, departmentIds),
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: MEMBERS_KEY }),
  });
}
