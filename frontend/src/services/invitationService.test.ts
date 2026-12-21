import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { companyAdminSession } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { acceptInvitation, getInvitationPreview } from "./invitationService";

describe("invitationService", () => {
  it("should return the company and the invitee of a valid invitation", async () => {
    const preview = await getInvitationPreview("tok-1");

    expect(preview).toMatchObject({ companyName: "Posto Itobi", inviteeName: "Ana Lima", existingAccount: false });
  });

  it("should reject with 410 when the invitation expired", async () => {
    server.use(http.get("*/api/v1/public/invitations/:token", () => problem(410, "invitation-expired", "Expirou.")));

    await expect(getInvitationPreview("tok-1")).rejects.toMatchObject({ status: 410 });
  });

  it("should post the password, the acceptance and the versions to the token url", async () => {
    let received: { token: unknown; body: unknown } | undefined;
    server.use(
      http.post("*/api/v1/public/invitations/:token/accept", async ({ request, params }) => {
        received = { token: params.token, body: await request.json() };
        return HttpResponse.json(companyAdminSession());
      }),
    );
    const request = {
      password: "girassol-na-janela",
      acceptTerms: true,
      termsVersion: "2026-12",
      privacyVersion: "2026-12",
    };

    const session = await acceptInvitation("tok-1", request);

    expect(received).toEqual({ token: "tok-1", body: request });
    expect(session.user.name).toBe("Maria Souza");
  });
});
