import { screen } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { sessionWithRole } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { CurrentPath, renderWithProviders } from "@/test/renderWithProviders";
import type { CompanyRole } from "@/types/session";
import { ADMIN_ONLY } from "@/utils/roles";
import { HomeRedirect } from "./HomeRedirect";
import { RequireAuth } from "./RequireAuth";
import { RequireRole } from "./RequireRole";

function renderGuarded(role: CompanyRole, initialPath: string) {
  server.use(http.get("*/api/v1/auth/session", () => HttpResponse.json(sessionWithRole(role))));
  return renderWithProviders(
    <Routes>
      <Route element={<RequireAuth />}>
        <Route path="/" element={<HomeRedirect />} />
        <Route element={<RequireRole roles={ADMIN_ONLY} />}>
          <Route path="/estrutura" element={<p>Área do admin</p>} />
        </Route>
      </Route>
      <Route path="*" element={<CurrentPath />} />
    </Routes>,
    initialPath,
  );
}

describe("RequireRole", () => {
  it("should show the page when the role is allowed", async () => {
    renderGuarded("COMPANY_ADMIN", "/estrutura");

    expect(await screen.findByText("Área do admin")).toBeVisible();
  });

  it("should send a manager to their start page when the role is not allowed", async () => {
    renderGuarded("MANAGER", "/estrutura");

    expect(await screen.findByText("Página /funcionarios")).toBeVisible();
  });

  it("should open the employee's own data from the start page", async () => {
    renderGuarded("EMPLOYEE", "/");

    expect(await screen.findByText("Página /meus-dados")).toBeVisible();
  });
});
