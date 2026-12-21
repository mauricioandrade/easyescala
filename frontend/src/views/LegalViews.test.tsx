import { screen } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { renderWithProviders } from "@/test/renderWithProviders";
import { PrivacyView } from "./PrivacyView";
import { TermsView } from "./TermsView";

describe("TermsView", () => {
  it("should show the pilot version from the link", () => {
    renderWithProviders(<TermsView />, "/termos?versao=2026-12");

    expect(screen.getByRole("heading", { name: "Termos de uso" })).toBeVisible();
    expect(screen.getByText(/Versão piloto 2026-12/)).toBeVisible();
  });

  it("should mark the text as pilot even without a version", () => {
    renderWithProviders(<TermsView />, "/termos");

    expect(screen.getByText(/^Versão piloto: texto provisório/)).toBeVisible();
  });
});

describe("PrivacyView", () => {
  it("should show the privacy policy with the pilot version", () => {
    renderWithProviders(<PrivacyView />, "/privacidade?versao=2026-12");

    expect(screen.getByRole("heading", { name: "Política de privacidade" })).toBeVisible();
    expect(screen.getByText(/LGPD/)).toBeVisible();
  });
});
