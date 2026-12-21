import { act, renderHook, waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { COMPANY_ETAG } from "@/test/fixtures/platform";
import { createTestQueryClient, createWrapper } from "@/test/renderWithProviders";
import { useCreateCompany } from "./useCreateCompany";
import {
  platformCompanyKey, usePlatformCompany, useResendAdminInvitation, useSubscriptionHistory,
} from "./usePlatformCompany";
import { usePlatformCompanies } from "./usePlatformCompanies";
import { useUpdateSubscription } from "./useUpdateSubscription";

describe("platform hooks", () => {
  it("should list the companies for the filter", async () => {
    const { result } = renderHook(() => usePlatformCompanies({ page: 0 }), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.data?.content).toHaveLength(1));
  });

  it("should load the company with its ETag and history", async () => {
    const wrapper = createWrapper();
    const company = renderHook(() => usePlatformCompany("c-10"), { wrapper });
    const history = renderHook(() => useSubscriptionHistory("c-10", 0), { wrapper });

    await waitFor(() => expect(company.result.current.data?.etag).toBe(COMPANY_ETAG));
    await waitFor(() => expect(history.result.current.data?.content).toHaveLength(1));
  });

  it("should keep the new version in the cache after updating the subscription", async () => {
    const queryClient = createTestQueryClient();
    const { result } = renderHook(() => useUpdateSubscription("c-10"), { wrapper: createWrapper(queryClient) });

    act(() => result.current.mutate({ etag: COMPANY_ETAG, body: { note: "Ajuste" } }));

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(queryClient.getQueryData(platformCompanyKey("c-10"))).toMatchObject({ etag: '"4"' });
  });

  it("should create a company and resend the invitation", async () => {
    const wrapper = createWrapper();
    const create = renderHook(() => useCreateCompany(), { wrapper });
    const resend = renderHook(() => useResendAdminInvitation("c-10"), { wrapper });

    act(() => create.result.current.mutate({
      cnpj: "12345678000195", legalName: "Posto", state: "PE", city: "Recife", plan: "Básico",
      maxActiveEmployees: 10, admin: { name: "Rita", email: "rita@itobi.com" },
    }));
    act(() => resend.result.current.mutate());

    await waitFor(() => expect(create.result.current.isSuccess).toBe(true));
    await waitFor(() => expect(resend.result.current.isSuccess).toBe(true));
  });
});
