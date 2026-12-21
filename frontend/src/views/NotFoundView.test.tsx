import { screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { renderWithProviders } from "@/test/renderWithProviders";
import { NotFoundView } from "./NotFoundView";

describe("NotFoundView", () => {
  it("should show the message and a link back to the start page", () => {
    renderWithProviders(<NotFoundView />, "/missing");

    expect(screen.getByRole("heading", { name: "Página não encontrada" })).toBeVisible();
    expect(screen.getByRole("link", { name: "Voltar para o início" })).toHaveAttribute("href", "/");
  });
});
