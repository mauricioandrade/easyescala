import { screen } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { multiCompanySession, platformAdminSession } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { CurrentPath, renderWithProviders } from "@/test/renderWithProviders";
import { RequireActiveCompany } from "./RequireActiveCompany";
import { RequireAuth } from "./RequireAuth";
import { RequirePlatformAdmin } from "./RequirePlatformAdmin";

function renderGuarded(initialPath: string) {
  return renderWithProviders(
    <Routes>
      <Route element={<RequireAuth />}>
        <Route element={<RequireActiveCompany />}>
          <Route path="/" element={<p>Início protegido</p>} />
        </Route>
        <Route element={<RequirePlatformAdmin />}>
          <Route path="/plataforma" element={<p>Plataforma protegida</p>} />
        </Route>
      </Route>
      <Route path="*" element={<CurrentPath />} />
    </Routes>,
    initialPath,
  );
}

describe("route guards", () => {
  it("should show the protected page when the user has an active company", async () => {
    renderGuarded("/");

    expect(await screen.findByText("Início protegido")).toBeVisible();
  });

  it("should redirect to the login when there is no session", async () => {
    server.use(http.get("*/api/v1/auth/session", () => problem(401, "unauthenticated", "Entre.")));

    renderGuarded("/");

    expect(await screen.findByText("Página /entrar")).toBeVisible();
  });

  it("should redirect to the company choice when no company is active", async () => {
    server.use(http.get("*/api/v1/auth/session", () => HttpResponse.json(multiCompanySession())));

    renderGuarded("/");

    expect(await screen.findByText("Página /escolher-empresa")).toBeVisible();
  });

  it("should keep a company admin out of the platform area", async () => {
    renderGuarded("/plataforma");

    expect(await screen.findByText("Página /funcionarios")).toBeVisible();
  });

  it("should let the platform admin into the platform area", async () => {
    server.use(http.get("*/api/v1/auth/session", () => HttpResponse.json(platformAdminSession())));

    renderGuarded("/plataforma");

    expect(await screen.findByText("Plataforma protegida")).toBeVisible();
  });

  it("should show an error with retry when the session cannot be loaded", async () => {
    server.use(http.get("*/api/v1/auth/session", () => new HttpResponse(null, { status: 500 })));

    renderGuarded("/");

    expect(await screen.findByRole("alert")).toHaveTextContent("Não foi possível carregar sua sessão");
    expect(screen.getByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });
});
