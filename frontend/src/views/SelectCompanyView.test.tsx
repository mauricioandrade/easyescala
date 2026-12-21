import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { RequireAuth } from "@/components/RequireAuth";
import { companyAdminSession, COMPANY_B, multiCompanySession } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { CurrentPath, renderWithProviders } from "@/test/renderWithProviders";
import { SelectCompanyView } from "./SelectCompanyView";

function renderSelect() {
  return renderWithProviders(
    <Routes>
      <Route element={<RequireAuth />}>
        <Route path="/escolher-empresa" element={<SelectCompanyView />} />
      </Route>
      <Route path="*" element={<CurrentPath />} />
    </Routes>,
    "/escolher-empresa",
  );
}

describe("SelectCompanyView", () => {
  it("should list every company the user can access", async () => {
    server.use(http.get("*/api/v1/auth/session", () => HttpResponse.json(multiCompanySession())));

    renderSelect();

    expect(await screen.findByRole("button", { name: /Posto Itobi/ })).toBeVisible();
    expect(screen.getByRole("button", { name: /Posto Centro/ })).toHaveTextContent("Administrador");
  });

  it("should switch to the chosen company and open the start page", async () => {
    let chosen: unknown;
    server.use(
      http.get("*/api/v1/auth/session", () => HttpResponse.json(multiCompanySession())),
      http.put("*/api/v1/auth/active-company", async ({ request }) => {
        chosen = await request.json();
        return HttpResponse.json(companyAdminSession({ activeCompanyId: COMPANY_B }));
      }),
    );
    renderSelect();

    await userEvent.click(await screen.findByRole("button", { name: /Posto Centro/ }));

    expect(await screen.findByText("Página /")).toBeVisible();
    expect(chosen).toEqual({ companyId: COMPANY_B });
  });

  it("should show an error when the company cannot be opened", async () => {
    server.use(
      http.get("*/api/v1/auth/session", () => HttpResponse.json(multiCompanySession())),
      http.put("*/api/v1/auth/active-company", () => problem(404, "not-found", "Recurso não encontrado.")),
    );
    renderSelect();

    await userEvent.click(await screen.findByRole("button", { name: /Posto Centro/ }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Recurso não encontrado.");
  });

  it("should explain when the user has no company", async () => {
    server.use(http.get("*/api/v1/auth/session", () =>
      HttpResponse.json(companyAdminSession({ memberships: [], activeCompanyId: undefined }))));

    renderSelect();

    expect(await screen.findByText("Você não tem acesso a nenhuma empresa no momento.")).toBeVisible();
    expect(screen.getByRole("button", { name: "Sair" })).toBeVisible();
  });
});
