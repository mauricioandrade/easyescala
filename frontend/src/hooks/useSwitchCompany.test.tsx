import { act, renderHook, waitFor } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { companyAdminSession, COMPANY_B } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { createTestQueryClient, createWrapper } from "@/test/renderWithProviders";
import { SESSION_KEY } from "./useSession";
import { useSwitchCompany } from "./useSwitchCompany";

describe("useSwitchCompany", () => {
  it("should store the session of the chosen company", async () => {
    server.use(http.put("*/api/v1/auth/active-company", () =>
      HttpResponse.json(companyAdminSession({ activeCompanyId: COMPANY_B }))));
    const queryClient = createTestQueryClient();
    const { result } = renderHook(() => useSwitchCompany(), { wrapper: createWrapper(queryClient) });

    act(() => result.current.mutate(COMPANY_B));

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(queryClient.getQueryData(SESSION_KEY)).toMatchObject({ activeCompanyId: COMPANY_B });
  });

  it("should expose the error when the company is not accessible", async () => {
    server.use(http.put("*/api/v1/auth/active-company", () => problem(404, "not-found", "Recurso não encontrado.")));
    const { result } = renderHook(() => useSwitchCompany(), { wrapper: createWrapper() });

    act(() => result.current.mutate(COMPANY_B));

    await waitFor(() => expect(result.current.error).toMatchObject({ status: 404 }));
  });
});
