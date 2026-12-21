import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { companyAdminSession, COMPANY_B } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { changePassword, getSession, login, logout, switchCompany } from "./authService";

describe("authService", () => {
  it("should return the session when the user is logged in", async () => {
    const session = await getSession();

    expect(session?.user.name).toBe("Maria Souza");
  });

  it("should return null when the session request is unauthorized", async () => {
    server.use(http.get("*/api/v1/auth/session", () => problem(401, "unauthenticated", "Entre para continuar.")));

    const session = await getSession();

    expect(session).toBeNull();
  });

  it("should rethrow when the session request fails for another reason", async () => {
    server.use(http.get("*/api/v1/auth/session", () => new HttpResponse(null, { status: 500 })));

    await expect(getSession()).rejects.toMatchObject({ status: 500 });
  });

  it("should post the credentials when logging in", async () => {
    let body: unknown;
    server.use(
      http.post("*/api/v1/auth/login", async ({ request }) => {
        body = await request.json();
        return HttpResponse.json(companyAdminSession());
      }),
    );

    await login({ email: "maria@posto.com", password: "segredo-123" });

    expect(body).toEqual({ email: "maria@posto.com", password: "segredo-123" });
  });

  it("should reject with the status when the credentials are wrong", async () => {
    server.use(
      http.post("*/api/v1/auth/login", () => problem(401, "invalid-credentials", "E-mail ou senha incorretos.")),
    );

    await expect(login({ email: "x@y.com", password: "errada" })).rejects.toMatchObject({ status: 401 });
  });

  it("should post to logout", async () => {
    let called = false;
    server.use(
      http.post("*/api/v1/auth/logout", () => {
        called = true;
        return new HttpResponse(null, { status: 204 });
      }),
    );

    await logout();

    expect(called).toBe(true);
  });

  it("should put the company id when switching company", async () => {
    let body: unknown;
    server.use(
      http.put("*/api/v1/auth/active-company", async ({ request }) => {
        body = await request.json();
        return HttpResponse.json(companyAdminSession({ activeCompanyId: COMPANY_B }));
      }),
    );

    const session = await switchCompany(COMPANY_B);

    expect(body).toEqual({ companyId: COMPANY_B });
    expect(session.activeCompanyId).toBe(COMPANY_B);
  });

  it("should put both passwords when changing the password", async () => {
    let body: unknown;
    server.use(
      http.put("*/api/v1/auth/password", async ({ request }) => {
        body = await request.json();
        return new HttpResponse(null, { status: 204 });
      }),
    );

    await changePassword({ currentPassword: "antiga-senha", newPassword: "nova-senha-forte" });

    expect(body).toEqual({ currentPassword: "antiga-senha", newPassword: "nova-senha-forte" });
  });
});
