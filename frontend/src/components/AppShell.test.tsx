import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { platformAdminSession } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { CurrentPath, renderWithProviders } from "@/test/renderWithProviders";
import { AppShell } from "./AppShell";
import { RequireAuth } from "./RequireAuth";

function Broken(): never {
  throw new Error("quebrou");
}

function renderShell(child = <p>Conteúdo</p>, initialPath = "/") {
  return renderWithProviders(
    <Routes>
      <Route element={<RequireAuth />}>
        <Route element={<AppShell />}>
          <Route path="/" element={child} />
          <Route path="/quebrada" element={<Broken />} />
        </Route>
      </Route>
      <Route path="*" element={<CurrentPath />} />
    </Routes>,
    initialPath,
  );
}

describe("AppShell", () => {
  it("should show the user, the company and the navigation of a company admin", async () => {
    renderShell();

    expect(await screen.findByText(/Maria Souza/)).toHaveTextContent("Posto Itobi");
    expect(screen.getByRole("navigation", { name: "Principal" })).toHaveTextContent("Funcionários");
    expect(screen.getByText("Conteúdo")).toBeVisible();
  });

  it("should show the companies link to the platform admin", async () => {
    server.use(http.get("*/api/v1/auth/session", () => HttpResponse.json(platformAdminSession())));

    renderShell();

    expect(await screen.findByRole("link", { name: "Empresas" })).toHaveAttribute("href", "/plataforma");
  });

  it("should go to the login after logging out", async () => {
    renderShell();

    await userEvent.click(await screen.findByRole("button", { name: "Sair" }));

    expect(await screen.findByText("Página /entrar")).toBeVisible();
  });

  it("should keep the layout and show an error when the view crashes", async () => {
    renderShell(<Broken />);

    expect(await screen.findByRole("alert")).toHaveTextContent("Esta tela encontrou um erro");
    expect(screen.getByRole("button", { name: "Sair" })).toBeVisible();
  });

  it("should show the next view when navigating away from a crashed view", async () => {
    renderShell(<p>Conteúdo</p>, "/quebrada");
    await screen.findByRole("alert");

    await userEvent.click(screen.getByRole("link", { name: "EasyEscala" }));

    expect(await screen.findByText("Conteúdo")).toBeVisible();
  });
});
