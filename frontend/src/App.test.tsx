import { render, screen } from "@testing-library/react";
import { http } from "msw";
import { describe, expect, it } from "vitest";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { App } from "./App";

describe("App", () => {
  it("should render the not found page when the route does not exist", async () => {
    window.history.pushState({}, "", "/rota-inexistente");

    render(<App />);

    expect(await screen.findByRole("heading", { name: "Página não encontrada" })).toBeVisible();
  });

  it("should open the login when a visitor opens the start page", async () => {
    server.use(http.get("*/api/v1/auth/session", () => problem(401, "unauthenticated", "Entre.")));
    window.history.pushState({}, "", "/");

    render(<App />);

    expect(await screen.findByRole("heading", { name: "Entrar" })).toBeVisible();
  });

  it("should open the employees page when a logged in company admin opens the start page", async () => {
    window.history.pushState({}, "", "/");

    render(<App />);

    expect(await screen.findByRole("heading", { name: "Funcionários" })).toBeVisible();
  });
});
