import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { renderWithProviders } from "@/test/renderWithProviders";
import { ResetPasswordView } from "./ResetPasswordView";

const TOKEN_URL = "*/api/v1/public/password-resets/:token";

function renderReset() {
  return renderWithProviders(
    <Routes>
      <Route path="/redefinir-senha/:token" element={<ResetPasswordView />} />
    </Routes>,
    "/redefinir-senha/tok-1",
  );
}

async function choosePassword(password: string) {
  await userEvent.type(await screen.findByLabelText("Nova senha"), password);
  await userEvent.type(screen.getByLabelText("Confirme a nova senha"), password);
  await userEvent.click(screen.getByRole("button", { name: "Salvar nova senha" }));
}

describe("ResetPasswordView", () => {
  it("should show the loading state while the link is checked", () => {
    renderReset();

    expect(screen.getByRole("status")).toHaveTextContent("Carregando");
  });

  it("should warn when the link is invalid or expired", async () => {
    server.use(http.get(TOKEN_URL, () => problem(404, "not-found", "x")));

    renderReset();

    expect(await screen.findByRole("alert")).toHaveTextContent("inválido, já foi usado ou expirou");
    expect(screen.getByRole("link", { name: "Pedir um novo link" })).toHaveAttribute("href", "/esqueci-senha");
  });

  it("should show the error with retry when the link check fails", async () => {
    server.use(http.get(TOKEN_URL, () => new HttpResponse(null, { status: 500 })));

    renderReset();

    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });

  it("should confirm when the new password is saved", async () => {
    renderReset();

    await choosePassword("girassol-na-janela");

    expect(await screen.findByRole("status")).toHaveTextContent("Senha redefinida");
  });

  it("should show the reason on the field when the password is weak", async () => {
    server.use(http.post(TOKEN_URL, () => problem(422, "weak-password", "Essa senha é muito comum.")));
    renderReset();

    await choosePassword("senha123456");

    expect(await screen.findByLabelText("Nova senha")).toHaveAccessibleDescription(/Essa senha é muito comum\./);
  });

  it("should warn when the link expires while the user types", async () => {
    server.use(http.post(TOKEN_URL, () => problem(404, "not-found", "x")));
    renderReset();

    await choosePassword("girassol-na-janela");

    expect(await screen.findByRole("link", { name: "Pedir um novo link" })).toBeVisible();
  });

  it("should not send when the confirmation differs", async () => {
    renderReset();

    await userEvent.type(await screen.findByLabelText("Nova senha"), "girassol-na-janela");
    await userEvent.type(screen.getByLabelText("Confirme a nova senha"), "outra-senha-qualquer");
    await userEvent.click(screen.getByRole("button", { name: "Salvar nova senha" }));

    expect(await screen.findByText("As senhas não conferem.")).toBeVisible();
  });
});
