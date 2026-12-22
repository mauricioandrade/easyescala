import { screen } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { subscription } from "@/test/fixtures/admin";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { EmployeeLimitIndicator } from "./EmployeeLimitIndicator";

const SUBSCRIPTION_URL = "*/api/v1/subscription";

function respondWith(activeEmployees: number, nearEmployeeLimit: boolean) {
  server.use(http.get(SUBSCRIPTION_URL, () =>
    HttpResponse.json(subscription({ activeEmployees, maxActiveEmployees: 10, nearEmployeeLimit }))));
}

describe("EmployeeLimitIndicator", () => {
  it("should warn when the company is near the plan limit", async () => {
    respondWith(9, true);

    renderWithProviders(<EmployeeLimitIndicator isEnabled />);

    expect(await screen.findByText(/9 de 10 funcionários/)).toHaveTextContent("perto do limite do plano");
  });

  it("should show the count without warning when there is room", async () => {
    respondWith(8, false);

    renderWithProviders(<EmployeeLimitIndicator isEnabled />);

    expect(await screen.findByText(/8 de 10 funcionários/)).not.toHaveTextContent("perto do limite");
  });

  it("should show a loading message while the count loads", () => {
    renderWithProviders(<EmployeeLimitIndicator isEnabled />);

    expect(screen.getByRole("status")).toHaveTextContent("Carregando funcionários");
  });

  it("should tell when the count is unavailable", async () => {
    server.use(http.get(SUBSCRIPTION_URL, () => problem(500, "internal-error", "Erro.")));

    renderWithProviders(<EmployeeLimitIndicator isEnabled />);

    expect(await screen.findByText("Contagem de funcionários indisponível")).toBeVisible();
  });

  it("should render nothing for a role without the indicator", () => {
    const { container } = renderWithProviders(<EmployeeLimitIndicator isEnabled={false} />);

    expect(container).toBeEmptyDOMElement();
  });
});
