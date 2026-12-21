import { screen } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { companyAdminSession, COMPANY_A } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { CurrentPath, renderWithProviders } from "@/test/renderWithProviders";
import { RequireAuth } from "./RequireAuth";
import { RequireCompanyAdmin } from "./RequireCompanyAdmin";

function renderGuarded() {
  return renderWithProviders(
    <Routes>
      <Route element={<RequireAuth />}>
        <Route element={<RequireCompanyAdmin />}>
          <Route path="/admin/membros" element={<p>Área do admin</p>} />
        </Route>
      </Route>
      <Route path="*" element={<CurrentPath />} />
    </Routes>,
    "/admin/membros",
  );
}

describe("RequireCompanyAdmin", () => {
  it("should let a company admin in", async () => {
    renderGuarded();

    expect(await screen.findByText("Área do admin")).toBeVisible();
  });

  it("should send a manager back to the start page", async () => {
    server.use(http.get("*/api/v1/auth/session", () => HttpResponse.json(companyAdminSession({
      memberships: [{ companyId: COMPANY_A, companyName: "Posto Itobi", role: "MANAGER" }],
    }))));

    renderGuarded();

    expect(await screen.findByText("Página /")).toBeVisible();
  });
});
