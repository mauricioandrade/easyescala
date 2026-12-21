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
const ADMIN_ROLE = "COMPANY_ADMIN";

export type NewInvitation = { name: string; email: string };

function adminInvitationUrl(id: string): string {
  return `${INVITATIONS_URL}/${encodeURIComponent(id)}`;
}

export function listInvitations(page: number): Promise<Page<Invitation>> {
  return apiGet<Page<Invitation>>(withQuery(INVITATIONS_URL, { page }));
}

export function createInvitation(invitation: NewInvitation): Promise<Invitation> {
  return apiPost<Invitation>(INVITATIONS_URL, { ...invitation, role: ADMIN_ROLE });
}

export function resendInvitation(id: string): Promise<Invitation> {
  return apiPost<Invitation>(`${adminInvitationUrl(id)}/resend`);
}

export function revokeInvitation(id: string): Promise<void> {
  return apiDelete(adminInvitationUrl(id));
}
