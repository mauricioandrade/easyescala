import { render, screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { App } from "./App";

describe("App", () => {
  it("should render the not found page when the route does not exist", async () => {
    window.history.pushState({}, "", "/rota-inexistente");

    render(<App />);

    expect(await screen.findByRole("heading", { name: "Página não encontrada" })).toBeVisible();
  });
});
