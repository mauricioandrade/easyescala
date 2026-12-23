import type { Member, MemberStatus } from "@/types/admin";
import type { Page } from "@/types/page";
import { withQuery } from "@/utils/queryString";
import { apiGet, apiPatch, apiPut } from "./apiClient";

const MEMBERS_URL = "/api/v1/members";
export type MemberRole = "COMPANY_ADMIN" | "MANAGER";

function memberUrl(id: string): string {
  return `${MEMBERS_URL}/${encodeURIComponent(id)}`;
}

export function listMembers(role: MemberRole, page: number): Promise<Page<Member>> {
  return apiGet<Page<Member>>(withQuery(MEMBERS_URL, { role, page }));
}

export function updateMemberDepartments(id: string, departmentIds: string[]): Promise<Member> {
  return apiPut<Member>(`${memberUrl(id)}/departments`, { departmentIds });
}

export function updateMemberStatus(id: string, status: MemberStatus): Promise<Member> {
  return apiPatch<Member>(memberUrl(id), { status });
}
