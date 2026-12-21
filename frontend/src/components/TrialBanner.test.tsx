import { screen } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { subscription } from "@/test/fixtures/admin";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { TrialBanner } from "./TrialBanner";

describe("TrialBanner", () => {
  it("should show the days left of the trial", async () => {
    server.use(http.get("*/api/v1/subscription", () => HttpResponse.json(subscription({ trialDaysLeft: 5 }))));

    renderWithProviders(<TrialBanner isCompanyAdmin />);

    expect(await screen.findByRole("status")).toHaveTextContent("Teste grátis: 5 dias restantes");
  });

  it("should warn when the subscription is suspended", async () => {
    server.use(http.get("*/api/v1/subscription", () => HttpResponse.json(subscription({ status: "SUSPENDED" }))));

    renderWithProviders(<TrialBanner isCompanyAdmin />);

    expect(await screen.findByRole("alert")).toHaveTextContent("Assinatura suspensa, fale com o suporte");
  });

  it("should show nothing to someone who is not a company admin", () => {
    renderWithProviders(<TrialBanner isCompanyAdmin={false} />);

    expect(screen.queryByRole("status")).not.toBeInTheDocument();
  });
});
