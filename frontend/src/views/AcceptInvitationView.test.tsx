import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { invitationPreview } from "@/test/fixtures/invitation";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { CurrentPath, renderWithProviders } from "@/test/renderWithProviders";
import { AcceptInvitationView } from "./AcceptInvitationView";

const PREVIEW_URL = "*/api/v1/public/invitations/:token";
const ACCEPT_URL = "*/api/v1/public/invitations/:token/accept";

function renderInvitation() {
  return renderWithProviders(
    <Routes>
      <Route path="/convite/:token" element={<AcceptInvitationView />} />
      <Route path="*" element={<CurrentPath />} />
    </Routes>,
    "/convite/tok-1",
  );
}

async function fillNewAccount(password = "girassol-na-janela") {
  await userEvent.type(await screen.findByLabelText("Nova senha"), password);
  await userEvent.type(screen.getByLabelText("Confirme a nova senha"), password);
}

describe("AcceptInvitationView", () => {
  it("should show the company and the invitee name before accepting", async () => {
    renderInvitation();

    expect(await screen.findByRole("heading", { name: "Convite para Posto Itobi" })).toBeVisible();
    expect(screen.getByText(/Olá, Ana Lima/)).toBeVisible();
  });

  it("should tell when the invitation is invalid", async () => {
    server.use(http.get(PREVIEW_URL, () => problem(404, "invitation-invalid", "Inválido.")));

    renderInvitation();

    expect(await screen.findByRole("heading", { name: "Convite inválido" })).toBeVisible();
    expect(screen.getByRole("alert")).toHaveTextContent("Peça um novo convite ao administrador da empresa.");
  });

  it("should ask for a new invitation when it expired", async () => {
    server.use(http.get(PREVIEW_URL, () => problem(410, "invitation-expired", "Expirou.")));

    renderInvitation();

    expect(await screen.findByRole("heading", { name: "Convite expirado" })).toBeVisible();
    expect(screen.getByRole("alert")).toHaveTextContent("Peça um novo convite ao administrador da empresa.");
  });

  it("should offer a retry when the invitation cannot be loaded", async () => {
    server.use(http.get(PREVIEW_URL, () => new HttpResponse(null, { status: 500 })));

    renderInvitation();

    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });

  it("should create the account, accept the terms and enter the app", async () => {
    let body: unknown;
    server.use(
      http.post(ACCEPT_URL, async ({ request }) => {
        body = await request.json();
        return HttpResponse.json({
          user: { id: "u-2", name: "Ana Lima", email: "ana@posto.com", platformAdmin: false },
          memberships: [{ companyId: "c-1", companyName: "Posto Itobi", role: "COMPANY_ADMIN" }],
          activeCompanyId: "c-1",
        });
      }),
    );
    renderInvitation();
    await fillNewAccount();

    await userEvent.click(screen.getByLabelText("Li e aceito os termos de uso e a política de privacidade."));
    await userEvent.click(screen.getByRole("button", { name: "Criar conta e entrar" }));

    expect(await screen.findByText("Página /funcionarios")).toBeVisible();
    expect(body).toEqual({
      password: "girassol-na-janela",
      acceptTerms: true,
      termsVersion: "2026-12",
      privacyVersion: "2026-12",
    });
  });

  it("should block the submission when the terms are not accepted", async () => {
    let called = false;
    server.use(http.post(ACCEPT_URL, () => {
      called = true;
      return HttpResponse.json({});
    }));
    renderInvitation();
    await fillNewAccount();

    await userEvent.click(screen.getByRole("button", { name: "Criar conta e entrar" }));

    expect(await screen.findByText(/aceite os termos de uso e a política de privacidade/)).toBeVisible();
    expect(called).toBe(false);
  });

  it("should show the reason on the password field when it is weak", async () => {
    server.use(http.post(ACCEPT_URL, () => problem(422, "weak-password", "Essa senha é muito comum.")));
    renderInvitation();
    await fillNewAccount("senha123456");

    await userEvent.click(screen.getByLabelText("Li e aceito os termos de uso e a política de privacidade."));
    await userEvent.click(screen.getByRole("button", { name: "Criar conta e entrar" }));

    expect(await screen.findByLabelText("Nova senha")).toHaveAccessibleDescription(/Essa senha é muito comum\./);
  });

  it("should ask an existing account to log in before accepting", async () => {
    server.use(
      http.get(PREVIEW_URL, () => HttpResponse.json(invitationPreview({ existingAccount: true }))),
      http.get("*/api/v1/auth/session", () => problem(401, "unauthenticated", "Entre.")),
    );

    renderInvitation();

    expect(await screen.findByText(/Você já tem uma conta com este e-mail/)).toBeVisible();
    expect(screen.queryByLabelText("Nova senha")).not.toBeInTheDocument();
    await userEvent.click(screen.getByRole("link", { name: "Entrar para aceitar" }));
    expect(await screen.findByText("Página /entrar")).toBeVisible();
  });

  it("should accept without a password when the existing account is logged in", async () => {
    let body: unknown;
    server.use(
      http.get(PREVIEW_URL, () => HttpResponse.json(invitationPreview({ existingAccount: true }))),
      http.post(ACCEPT_URL, async ({ request }) => {
        body = await request.json();
        return HttpResponse.json({
          user: { id: "u-1", name: "Maria Souza", email: "maria@posto.com", platformAdmin: false },
          memberships: [], activeCompanyId: undefined,
        });
      }),
    );
    renderInvitation();

    await userEvent.click(await screen.findByLabelText("Li e aceito os termos de uso e a política de privacidade."));
    await userEvent.click(screen.getByRole("button", { name: "Aceitar convite" }));

    expect(await screen.findByText("Página /escolher-empresa")).toBeVisible();
    expect(body).toMatchObject({ acceptTerms: true });
    expect(body).not.toHaveProperty("password");
  });

  it("should ask to log in with the right account when another user is logged in", async () => {
    server.use(
      http.get(PREVIEW_URL, () => HttpResponse.json(invitationPreview({ existingAccount: true }))),
      http.post(ACCEPT_URL, () => problem(401, "login-required", "Entre com a conta do convite.")),
    );
    renderInvitation();

    await userEvent.click(await screen.findByLabelText("Li e aceito os termos de uso e a política de privacidade."));
    await userEvent.click(screen.getByRole("button", { name: "Aceitar convite" }));

    expect(await screen.findByRole("link", { name: "Entrar para aceitar" })).toBeVisible();
  });

  it("should show the server message when the terms changed meanwhile", async () => {
    server.use(
      http.post(ACCEPT_URL, () => problem(422, "outdated-terms-version", "Os termos mudaram. Recarregue a página.")),
    );
    renderInvitation();
    await fillNewAccount();

    await userEvent.click(screen.getByLabelText("Li e aceito os termos de uso e a política de privacidade."));
    await userEvent.click(screen.getByRole("button", { name: "Criar conta e entrar" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Os termos mudaram. Recarregue a página.");
  });

  it("should switch to the expired message when the invitation expires during the form", async () => {
    server.use(http.post(ACCEPT_URL, () => problem(410, "invitation-expired", "Expirou.")));
    renderInvitation();
    await fillNewAccount();

    await userEvent.click(screen.getByLabelText("Li e aceito os termos de uso e a política de privacidade."));
    await userEvent.click(screen.getByRole("button", { name: "Criar conta e entrar" }));

    expect(await screen.findByRole("heading", { name: "Convite expirado" })).toBeVisible();
  });
});
