import { screen } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { RequireAuth } from "@/components/RequireAuth";
import { platformAdminSession } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { HomeView } from "./HomeView";

function renderHome() {
  return renderWithProviders(
    <Routes>
      <Route element={<RequireAuth />}>
        <Route path="/" element={<HomeView />} />
      </Route>
    </Routes>,
  );
}

describe("HomeView", () => {
  it("should greet the company admin with the active company", async () => {
    renderHome();

    expect(await screen.findByRole("heading", { name: "Olá, Maria" })).toBeVisible();
    expect(screen.getByText(/Posto Itobi/)).toBeVisible();
  });

  it("should describe the platform area to the platform admin", async () => {
    server.use(http.get("*/api/v1/auth/session", () => HttpResponse.json(platformAdminSession())));

    renderHome();

    expect(await screen.findByText(/Área da plataforma/)).toBeVisible();
  });
});
