import { http, HttpResponse, type HttpHandler } from "msw";
import { invitation, member, page, subscription } from "@/test/fixtures/admin";
import { invitationPreview } from "@/test/fixtures/invitation";
import { companyAdminSession } from "@/test/fixtures/session";

export const handlers: HttpHandler[] = [
  http.get("*/api/v1/auth/session", () => HttpResponse.json(companyAdminSession())),
  http.post("*/api/v1/auth/login", () => HttpResponse.json(companyAdminSession())),
  http.post("*/api/v1/auth/logout", () => new HttpResponse(null, { status: 204 })),
  http.put("*/api/v1/auth/active-company", () => HttpResponse.json(companyAdminSession())),
  http.put("*/api/v1/auth/password", () => new HttpResponse(null, { status: 204 })),
  http.post("*/api/v1/public/password-resets", () => new HttpResponse(null, { status: 202 })),
  http.get("*/api/v1/public/password-resets/:token", () => new HttpResponse(null, { status: 204 })),
  http.post("*/api/v1/public/password-resets/:token", () => new HttpResponse(null, { status: 204 })),
  http.get("*/api/v1/public/invitations/:token", () => HttpResponse.json(invitationPreview())),
  http.post("*/api/v1/public/invitations/:token/accept", () => HttpResponse.json(companyAdminSession())),
  http.get("*/api/v1/subscription", () => HttpResponse.json(subscription())),
  http.get("*/api/v1/notifications", () => HttpResponse.json(page([]))),
  http.post("*/api/v1/notifications/:id/read", () => new HttpResponse(null, { status: 204 })),
  http.get("*/api/v1/members", () => HttpResponse.json(page([member()]))),
  http.patch("*/api/v1/members/:id", () => HttpResponse.json(member({ status: "INACTIVE" }))),
  http.get("*/api/v1/invitations", () => HttpResponse.json(page([invitation()]))),
  http.post("*/api/v1/invitations", () => HttpResponse.json(invitation(), { status: 201 })),
  http.post("*/api/v1/invitations/:id/resend", () => HttpResponse.json(invitation())),
  http.delete("*/api/v1/invitations/:id", () => new HttpResponse(null, { status: 204 })),
];
