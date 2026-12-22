import type { Invitation } from "@/types/admin";
import type { components } from "@/types/api";
import type { InvitationPreview } from "@/types/invitation";
import type { Page } from "@/types/page";
import type { Session } from "@/types/session";
import { withQuery } from "@/utils/queryString";
import { apiDelete, apiGet, apiPost } from "./apiClient";

export type AcceptInvitationRequest = components["schemas"]["AcceptInvitationRequestV1"];

const PUBLIC_INVITATIONS_URL = "/api/v1/public/invitations";

function invitationUrl(token: string): string {
  return `${PUBLIC_INVITATIONS_URL}/${encodeURIComponent(token)}`;
}

export function getInvitationPreview(token: string): Promise<InvitationPreview> {
  return apiGet<InvitationPreview>(invitationUrl(token));
}

export function acceptInvitation(token: string, request: AcceptInvitationRequest): Promise<Session> {
  return apiPost<Session>(`${invitationUrl(token)}/accept`, request);
}

const INVITATIONS_URL = "/api/v1/invitations";
export type InvitedRole = "COMPANY_ADMIN" | "MANAGER";

export type NewInvitation = { name: string; email: string; role: InvitedRole; departmentIds?: string[] };

function adminInvitationUrl(id: string): string {
  return `${INVITATIONS_URL}/${encodeURIComponent(id)}`;
}

export function listInvitations(role: InvitedRole, page: number): Promise<Page<Invitation>> {
  return apiGet<Page<Invitation>>(withQuery(INVITATIONS_URL, { role, page }));
}

export function createInvitation(invitation: NewInvitation): Promise<Invitation> {
  return apiPost<Invitation>(INVITATIONS_URL, invitation);
}

export function resendInvitation(id: string): Promise<Invitation> {
  return apiPost<Invitation>(`${adminInvitationUrl(id)}/resend`);
}

export function revokeInvitation(id: string): Promise<void> {
  return apiDelete(adminInvitationUrl(id));
}
