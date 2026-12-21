import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { COMPANY_ETAG, companyDetail } from "@/test/fixtures/platform";
import { page } from "@/test/fixtures/admin";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import {
  createCompany, getCompany, listCompanies, listSubscriptionHistory, resendAdminInvitation, updateSubscription,
} from "./platformCompanyService";

const NEW_COMPANY = {
  cnpj: "12345678000195", legalName: "Posto", state: "PE", city: "Recife", plan: "Básico",
  maxActiveEmployees: 10, trialDays: 30, admin: { name: "Rita", email: "rita@itobi.com" },
};

describe("platformCompanyService", () => {
  it("should send the filter as query parameters", async () => {
    let query = "";
    server.use(http.get("*/api/v1/platform/companies", ({ request }) => {
      query = new URL(request.url).search;
      return HttpResponse.json(page([]));
    }));

    await listCompanies({ status: "SUSPENDED", q: "itobi", page: 1 });

    expect(query).toBe("?status=SUSPENDED&q=itobi&page=1");
  });

  it("should return the company with its version", async () => {
    expect(await getCompany("c-10")).toMatchObject({ etag: COMPANY_ETAG, company: { city: "Recife" } });
  });

  it("should send If-Match when updating the subscription", async () => {
    let ifMatch: string | null = null;
    server.use(http.patch("*/api/v1/platform/companies/:id/subscription", ({ request }) => {
      ifMatch = request.headers.get("If-Match");
      return HttpResponse.json(companyDetail(), { headers: { ETag: '"4"' } });
    }));

    const result = await updateSubscription("c-10", { etag: COMPANY_ETAG, body: { note: "Ajuste" } });

    expect(ifMatch).toBe(COMPANY_ETAG);
    expect(result.etag).toBe('"4"');
  });

  it("should reject with 412 when the version is stale", async () => {
    server.use(http.patch("*/api/v1/platform/companies/:id/subscription", () => problem(412, "stale-version", "x")));

    const update = updateSubscription("c-10", { etag: '"1"', body: { note: "x" } });

    await expect(update).rejects.toMatchObject({ status: 412 });
  });

  it("should create a company and list the history page", async () => {
    let historyPage: string | null = null;
    server.use(http.get("*/api/v1/platform/companies/:id/subscription-history", ({ request }) => {
      historyPage = new URL(request.url).searchParams.get("page");
      return HttpResponse.json(page([]));
    }));

    expect((await createCompany(NEW_COMPANY)).id).toBe("c-10");
    await listSubscriptionHistory("c-10", 2);

    expect(historyPage).toBe("2");
  });

  it("should resend the first admin invitation", async () => {
    expect((await resendAdminInvitation("c-10")).email).toBe("rita@itobi.com");
  });
});
