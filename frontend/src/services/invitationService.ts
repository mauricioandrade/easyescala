import type { components } from "@/types/api";
import type { InvitationPreview } from "@/types/invitation";
import type { Session } from "@/types/session";
import { apiGet, apiPost } from "./apiClient";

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
