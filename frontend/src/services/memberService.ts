import type { Member, MemberStatus } from "@/types/admin";
import type { Page } from "@/types/page";
import { withQuery } from "@/utils/queryString";
import { apiGet, apiPatch } from "./apiClient";

const MEMBERS_URL = "/api/v1/members";
const ADMIN_ROLE = "COMPANY_ADMIN";

export function listAdmins(page: number): Promise<Page<Member>> {
  return apiGet<Page<Member>>(withQuery(MEMBERS_URL, { role: ADMIN_ROLE, page }));
}

export function updateMemberStatus(id: string, status: MemberStatus): Promise<Member> {
  return apiPatch<Member>(`${MEMBERS_URL}/${encodeURIComponent(id)}`, { status });
}
