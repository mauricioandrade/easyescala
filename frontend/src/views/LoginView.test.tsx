import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { multiCompanySession, platformAdminSession } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { CurrentPath, renderWithProviders } from "@/test/renderWithProviders";
import { LoginView } from "./LoginView";

function renderLogin() {
  return renderWithProviders(
    <Routes>
      <Route path="/entrar" element={<LoginView />} />
      <Route path="*" element={<CurrentPath />} />
    </Routes>,
    "/entrar",
  );
}

async function submit(email = "maria@posto.com", password = "girassol-na-janela") {
  await userEvent.type(screen.getByLabelText("E-mail"), email);
  await userEvent.type(screen.getByLabelText("Senha"), password);
  await userEvent.click(screen.getByRole("button", { name: "Entrar" }));
}

describe("LoginView", () => {
  it("should go to the employees page when a single-company admin logs in", async () => {
    renderLogin();

    await submit();

    expect(await screen.findByText("Página /funcionarios")).toBeVisible();
  });

  it("should go to the company choice when the user has several companies", async () => {
    server.use(http.post("*/api/v1/auth/login", () => HttpResponse.json(multiCompanySession())));
    renderLogin();

    await submit();

    expect(await screen.findByText("Página /escolher-empresa")).toBeVisible();
  });

  it("should go to the platform area when the platform admin logs in", async () => {
    server.use(http.post("*/api/v1/auth/login", () => HttpResponse.json(platformAdminSession())));
    renderLogin();

    await submit();

    expect(await screen.findByText("Página /plataforma")).toBeVisible();
  });

  it("should show the generic message when the credentials are wrong", async () => {
    server.use(http.post("*/api/v1/auth/login", () => problem(401, "invalid-credentials", "Detalhe do servidor")));
    renderLogin();

    await submit();

    expect(await screen.findByRole("alert")).toHaveTextContent("E-mail ou senha incorretos.");
  });

  it("should tell the user to wait when there were too many attempts", async () => {
    server.use(http.post("*/api/v1/auth/login", () => problem(429, "too-many-requests", "x")));
    renderLogin();

    await submit();

    expect(await screen.findByRole("alert")).toHaveTextContent("Muitas tentativas");
  });

  it("should validate the email format before sending", async () => {
    renderLogin();

    await submit("nao-e-email");

    expect(await screen.findByText("Informe um e-mail válido.")).toBeVisible();
  });

  it("should go back to the page the user wanted after logging in", async () => {
    renderWithProviders(
      <Routes>
        <Route path="/entrar" element={<LoginView />} />
        <Route path="*" element={<CurrentPath />} />
      </Routes>,
      { pathname: "/entrar", state: { from: "/senha" } },
    );

    await submit();

    expect(await screen.findByText("Página /senha")).toBeVisible();
  });
});
