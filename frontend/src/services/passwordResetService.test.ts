import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { requestPasswordReset, resetPassword, validateResetToken } from "./passwordResetService";

describe("passwordResetService", () => {
  it("should post the email when requesting a reset", async () => {
    let body: unknown;
    server.use(
      http.post("*/api/v1/public/password-resets", async ({ request }) => {
        body = await request.json();
        return new HttpResponse(null, { status: 202 });
      }),
    );

    await requestPasswordReset("maria@posto.com");

    expect(body).toEqual({ email: "maria@posto.com" });
  });

  it("should resolve when the token is valid", async () => {
    await expect(validateResetToken("abc")).resolves.toBeUndefined();
  });

  it("should reject with 404 when the token is invalid", async () => {
    server.use(
      http.get("*/api/v1/public/password-resets/:token", () => problem(404, "not-found", "Recurso não encontrado.")),
    );

    await expect(validateResetToken("abc")).rejects.toMatchObject({ status: 404 });
  });

  it("should post the new password to the token url", async () => {
    let received: { token: unknown; body: unknown } | undefined;
    server.use(
      http.post("*/api/v1/public/password-resets/:token", async ({ request, params }) => {
        received = { token: params.token, body: await request.json() };
        return new HttpResponse(null, { status: 204 });
      }),
    );

    await resetPassword("tok-1", "nova-senha-forte");

    expect(received).toEqual({ token: "tok-1", body: { newPassword: "nova-senha-forte" } });
  });
});
