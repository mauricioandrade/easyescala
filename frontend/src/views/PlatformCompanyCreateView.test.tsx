import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { companyDetail } from "@/test/fixtures/platform";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { CurrentPath, renderWithProviders } from "@/test/renderWithProviders";
import { PlatformCompanyCreateView } from "./PlatformCompanyCreateView";

function renderCreate() {
  return renderWithProviders(
    <Routes>
      <Route path="/plataforma/empresas/nova" element={<PlatformCompanyCreateView />} />
      <Route path="*" element={<CurrentPath />} />
    </Routes>,
    "/plataforma/empresas/nova",
  );
}

async function fillCompany(cnpj = "12345678000195") {
  await userEvent.type(screen.getByLabelText("CNPJ"), cnpj);
  await userEvent.type(screen.getByLabelText("Razão social"), "Posto Itobi Ltda");
  await userEvent.type(screen.getByLabelText("UF"), "pe");
  await userEvent.type(screen.getByLabelText("Município"), "Recife");
  await userEvent.type(screen.getByLabelText("Plano"), "Básico");
  await userEvent.type(screen.getByLabelText("Limite de funcionários ativos"), "25");
  await userEvent.type(screen.getByLabelText("Nome do admin"), "Rita Alves");
  await userEvent.type(screen.getByLabelText("E-mail do admin"), "rita@itobi.com");
}

const submit = () => userEvent.click(screen.getByRole("button", { name: "Cadastrar empresa" }));

describe("PlatformCompanyCreateView", () => {
  it("should point out every missing field before sending", async () => {
    renderCreate();

    await submit();

    expect(await screen.findByText("Informe um CNPJ com 14 caracteres.")).toBeVisible();
    expect(screen.getByText("Informe a razão social.")).toBeVisible();
    expect(screen.getByText("Informe um número.")).toBeVisible();
    expect(screen.getByText("Informe o nome do admin.")).toBeVisible();
  });

  it("should start the trial with 30 days", () => {
    renderCreate();

    expect(screen.getByLabelText("Dias de teste")).toHaveValue(30);
  });

  it("should mask the CNPJ as it is typed, letters included", async () => {
    renderCreate();

    await userEvent.type(screen.getByLabelText("CNPJ"), "12abc34501de35");

    expect(screen.getByLabelText("CNPJ")).toHaveValue("12.ABC.345/01DE-35");
  });

  it("should send the company and open its page", async () => {
    let body: unknown;
    server.use(http.post("*/api/v1/platform/companies", async ({ request }) => {
      body = await request.json();
      return HttpResponse.json(companyDetail(), { status: 201 });
    }));
    renderCreate();

    await fillCompany();
    await submit();

    expect(await screen.findByText("Página /plataforma/empresas/c-10")).toBeVisible();
    expect(body).toEqual({
      cnpj: "12345678000195", legalName: "Posto Itobi Ltda", state: "PE", city: "Recife", plan: "Básico",
      maxActiveEmployees: 25, trialDays: 30, admin: { name: "Rita Alves", email: "rita@itobi.com" },
    });
  });

  it("should show the conflict on the CNPJ field when it is already registered", async () => {
    server.use(http.post("*/api/v1/platform/companies", () =>
      problem(409, "cnpj-already-registered", "Este CNPJ já está cadastrado.")));
    renderCreate();

    await fillCompany();
    await submit();

    expect(await screen.findByText("Este CNPJ já está cadastrado.")).toBeVisible();
    expect(screen.getByLabelText("CNPJ")).toHaveAttribute("aria-invalid", "true");
    expect(screen.getByLabelText("CNPJ")).toHaveFocus();
  });

  it("should show server validation errors on their fields", async () => {
    server.use(http.post("*/api/v1/platform/companies", () => HttpResponse.json(
      { type: "https://easyescala.com.br/problems/validation", detail: "Dados inválidos.",
        errors: [{ field: "admin.email", message: "E-mail inválido." }] },
      { status: 400 },
    )));
    renderCreate();

    await fillCompany();
    await submit();

    expect(await screen.findByText("E-mail inválido.")).toBeVisible();
    expect(screen.getByLabelText("E-mail do admin")).toHaveFocus();
    expect(screen.queryByText("Dados inválidos.")).not.toBeInTheDocument();
  });

  it("should show other failures above the form", async () => {
    server.use(http.post("*/api/v1/platform/companies", () => new HttpResponse(null, { status: 500 })));
    renderCreate();

    await fillCompany();
    await submit();

    expect(await screen.findByRole("alert")).toBeVisible();
  });
});
