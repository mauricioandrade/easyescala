import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { page } from "@/test/fixtures/admin";
import { COMPANY_ETAG, companyDetail } from "@/test/fixtures/platform";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { PlatformCompanyDetailView } from "./PlatformCompanyDetailView";

const COMPANY_URL = "*/api/v1/platform/companies/:id";
const SUBSCRIPTION_URL = "*/api/v1/platform/companies/:id/subscription";

function renderDetail() {
  return renderWithProviders(
    <Routes>
      <Route path="/plataforma/empresas/:companyId" element={<PlatformCompanyDetailView />} />
    </Routes>,
    "/plataforma/empresas/c-10",
  );
}

async function changeLimit(limit: string, note = "Contrato assinado.") {
  const field = await screen.findByLabelText("Limite de funcionários ativos");
  await userEvent.clear(field);
  await userEvent.type(field, limit);
  if (note) await userEvent.type(screen.getByLabelText("Observação"), note);
  await userEvent.click(screen.getByRole("button", { name: "Salvar assinatura" }));
}

describe("PlatformCompanyDetailView", () => {
  it("should show the company data and its first admin invitation", async () => {
    renderDetail();

    expect(await screen.findByRole("heading", { name: "Posto Itobi" })).toBeVisible();
    expect(screen.getByText("Recife/PE")).toBeVisible();
    expect(screen.getByText(/Rita Alves/)).toBeVisible();
    expect(screen.getByLabelText("Plano")).toHaveValue("Básico");
  });

  it("should say the company was not found", async () => {
    server.use(http.get(COMPANY_URL, () => problem(404, "not-found", "Não encontrado.")));

    renderDetail();

    expect(await screen.findByText("Empresa não encontrada.")).toBeVisible();
  });

  it("should show the error state with retry when loading fails", async () => {
    server.use(http.get(COMPANY_URL, () => new HttpResponse(null, { status: 500 })));

    renderDetail();

    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });

  it("should update the subscription sending the version it was read with", async () => {
    let request: { ifMatch: string | null; body: unknown } | undefined;
    server.use(http.patch(SUBSCRIPTION_URL, async ({ request: incoming }) => {
      request = { ifMatch: incoming.headers.get("If-Match"), body: await incoming.json() };
      return HttpResponse.json(companyDetail({ maxActiveEmployees: 40 }), { headers: { ETag: '"4"' } });
    }));
    renderDetail();

    await changeLimit("40");

    await expect.poll(() => request?.ifMatch).toBe(COMPANY_ETAG);
    expect(request?.body).toEqual({
      plan: "Básico", maxActiveEmployees: 40, trialEndsOn: "2027-01-20", status: "TRIAL", note: "Contrato assinado.",
    });
    expect(await screen.findByText("8 de 40")).toBeVisible();
  });

  it("should require a note before saving", async () => {
    renderDetail();

    await changeLimit("40", "");

    expect(await screen.findByText("Escreva o motivo da alteração.")).toBeVisible();
  });

  it("should ask to reload when someone else changed the subscription", async () => {
    let reads = 0;
    server.use(
      http.get(COMPANY_URL, () => {
        reads += 1;
        return HttpResponse.json(companyDetail(), { headers: { ETag: `"${reads + 2}"` } });
      }),
      http.patch(SUBSCRIPTION_URL, () => problem(412, "stale-version", "A assinatura foi alterada.")),
    );
    renderDetail();

    await changeLimit("40");

    expect(await screen.findByRole("alert")).toHaveTextContent("Os dados desta empresa mudaram");
    await userEvent.click(screen.getByRole("button", { name: "Recarregar" }));
    await expect.poll(() => reads).toBe(2);
    expect(await screen.findByLabelText("Limite de funcionários ativos")).toHaveValue(25);
  });

  it("should show the subscription history with author, changes and note", async () => {
    renderDetail();

    const history = await screen.findByRole("region", { name: "Histórico da assinatura" });
    expect(await within(history).findByText("Situação: Em teste → Ativo")).toBeVisible();
    expect(within(history).getByText("Limite de funcionários: 25 → 40")).toBeVisible();
    expect(within(history).getByText(/Paula Plataforma/)).toBeVisible();
    expect(within(history).getByText("“Contrato assinado.”")).toBeVisible();
  });

  it("should say when the subscription has no history", async () => {
    server.use(http.get(`${COMPANY_URL}/subscription-history`, () => HttpResponse.json(page([]))));

    renderDetail();

    expect(await screen.findByText("Nenhuma alteração registrada.")).toBeVisible();
  });

  it("should resend the first admin invitation", async () => {
    let resent = false;
    server.use(http.post(`${COMPANY_URL}/admin-invitation/resend`, () => {
      resent = true;
      return HttpResponse.json(companyDetail().firstAdminInvitation);
    }));
    renderDetail();

    await userEvent.click(await screen.findByRole("button", { name: "Reenviar convite" }));

    await expect.poll(() => resent).toBe(true);
  });

  it("should hide the resend button once the admin accepted", async () => {
    const accepted = companyDetail();
    if (accepted.firstAdminInvitation) accepted.firstAdminInvitation.status = "ACCEPTED";
    server.use(http.get(COMPANY_URL, () => HttpResponse.json(accepted, { headers: { ETag: COMPANY_ETAG } })));
    renderDetail();

    await screen.findByRole("heading", { name: "Posto Itobi" });

    expect(screen.queryByRole("button", { name: "Reenviar convite" })).not.toBeInTheDocument();
  });
});
