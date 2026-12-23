import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { invitation, member, page } from "@/test/fixtures/admin";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { createInvitation, listInvitations, resendInvitation, revokeInvitation } from "./invitationService";
import { listMembers, updateMemberStatus } from "./memberService";
import { listUnreadNotifications, markNotificationRead } from "./notificationService";
import { getSubscription } from "./subscriptionService";

function captureUrl(method: "get" | "post" | "delete", path: string, response: () => Response) {
  const calls: string[] = [];
  server.use(http[method](path, ({ request }) => {
    calls.push(request.url);
    return response();
  }));
  return calls;
}

describe("memberService", () => {
  it("should list only the company admins of the requested page", async () => {
    const calls = captureUrl("get", "*/api/v1/members", () => HttpResponse.json(page([member()])));

    const result = await listMembers("COMPANY_ADMIN", 2);

    expect(new URL(calls[0] ?? "").searchParams.toString()).toBe("role=COMPANY_ADMIN&page=2");
    expect(result.content).toHaveLength(1);
  });

  it("should patch the new status of the member", async () => {
    let body: unknown;
    server.use(http.patch("*/api/v1/members/m-1", async ({ request }) => {
      body = await request.json();
      return HttpResponse.json(member({ status: "INACTIVE" }));
    }));

    await updateMemberStatus("m-1", "INACTIVE");

    expect(body).toEqual({ status: "INACTIVE" });
  });

  it("should reject with the reason when the last admin is deactivated", async () => {
    server.use(http.patch("*/api/v1/members/:id", () => problem(422, "last-active-admin", "Precisa de um admin.")));

    await expect(updateMemberStatus("m-1", "INACTIVE")).rejects.toMatchObject({ type: "last-active-admin" });
  });
});

describe("admin invitationService", () => {
  it("should list the invitations of the requested page", async () => {
    const calls = captureUrl("get", "*/api/v1/invitations", () => HttpResponse.json(page([invitation()])));

    await listInvitations("COMPANY_ADMIN", 1);

    expect(new URL(calls[0] ?? "").searchParams.toString()).toBe("role=COMPANY_ADMIN&page=1");
  });

  it("should create an admin invitation", async () => {
    let body: unknown;
    server.use(http.post("*/api/v1/invitations", async ({ request }) => {
      body = await request.json();
      return HttpResponse.json(invitation(), { status: 201 });
    }));

    await createInvitation({ name: "Ana Lima", email: "ana@posto.com", role: "COMPANY_ADMIN" });

    expect(body).toEqual({ name: "Ana Lima", email: "ana@posto.com", role: "COMPANY_ADMIN" });
  });

  it("should post to resend and delete to revoke", async () => {
    const resent = captureUrl("post", "*/api/v1/invitations/:id/resend", () => HttpResponse.json(invitation()));
    const revoked = captureUrl("delete", "*/api/v1/invitations/:id", () => new HttpResponse(null, { status: 204 }));

    await resendInvitation("i-1");
    await revokeInvitation("i-1");

    expect(resent[0]).toMatch(/\/api\/v1\/invitations\/i-1\/resend$/);
    expect(revoked[0]).toMatch(/\/api\/v1\/invitations\/i-1$/);
  });
});

describe("subscriptionService", () => {
  it("should return the subscription of the company", async () => {
    expect(await getSubscription()).toMatchObject({ status: "TRIAL", trialDaysLeft: 12 });
  });

  it("should return null when the company has no subscription", async () => {
    server.use(http.get("*/api/v1/subscription", () => problem(404, "not-found", "x")));

    expect(await getSubscription()).toBeNull();
  });

  it("should rethrow other errors", async () => {
    server.use(http.get("*/api/v1/subscription", () => new HttpResponse(null, { status: 500 })));

    await expect(getSubscription()).rejects.toMatchObject({ status: 500 });
  });
});

describe("notificationService", () => {
  it("should ask only for the unread notifications", async () => {
    const calls = captureUrl("get", "*/api/v1/notifications", () => HttpResponse.json(page([])));

    await listUnreadNotifications();

    expect(new URL(calls[0] ?? "").searchParams.get("unread")).toBe("true");
  });

  it("should post to mark a notification as read", async () => {
    const calls = captureUrl("post", "*/api/v1/notifications/:id/read", () => new HttpResponse(null, { status: 204 }));

    await markNotificationRead("n-1");

    expect(calls[0]).toMatch(/\/notifications\/n-1\/read$/);
  });
});
