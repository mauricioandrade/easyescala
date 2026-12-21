import { QueryClientProvider, useMutation, useQuery, type QueryClient } from "@tanstack/react-query";
import { act, render, renderHook, screen, waitFor } from "@testing-library/react";
import type { ReactElement, ReactNode } from "react";
import { http } from "msw";
import { MemoryRouter, Route, Routes } from "react-router";
import { describe, expect, it } from "vitest";
import { RequireAuth } from "@/components/RequireAuth";
import { SESSION_KEY } from "@/hooks/useSession";
import { apiGet } from "@/services/apiClient";
import { companyAdminSession } from "@/test/fixtures/session";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { CurrentPath } from "@/test/renderWithProviders";
import { ApiError } from "@/types/apiError";
import { createQueryClient, isSessionEnded, shouldRetry } from "./queryClient";

const PROBLEMS = "https://easyescala.com.br/problems/";

function Members() {
  const members = useQuery({ queryKey: ["members"], queryFn: () => apiGet("/api/v1/members") });
  return <p>{members.isError ? "Erro na lista" : "Lista de admins"}</p>;
}

function wrapperFor(queryClient: QueryClient): (props: { children: ReactNode }) => ReactElement {
  return function Wrapper({ children }: { children: ReactNode }) {
    return <QueryClientProvider client={queryClient}>{children}</QueryClientProvider>;
  };
}

function failingAction(queryClient: QueryClient, error: ApiError) {
  return renderHook(() => useMutation({ mutationFn: () => Promise.reject(error) }), {
    wrapper: wrapperFor(queryClient),
  });
}

describe("shouldRetry", () => {
  it("should not retry a client error", () => {
    expect(shouldRetry(0, new ApiError(404, { type: "not-found" }))).toBe(false);
  });

  it("should retry a server or network error at most twice", () => {
    expect(shouldRetry(0, new ApiError(503, {}))).toBe(true);
    expect(shouldRetry(1, new TypeError("Failed to fetch"))).toBe(true);
    expect(shouldRetry(2, new TypeError("Failed to fetch"))).toBe(false);
  });
});

describe("isSessionEnded", () => {
  it.each(["session-ended", "unauthenticated"])("should treat a 401 %s as the end of the session", (type) => {
    expect(isSessionEnded(new ApiError(401, { type: `${PROBLEMS}${type}` }))).toBe(true);
  });

  it("should not treat wrong credentials or other statuses as the end of the session", () => {
    expect(isSessionEnded(new ApiError(401, { type: `${PROBLEMS}invalid-credentials` }))).toBe(false);
    expect(isSessionEnded(new ApiError(403, { type: `${PROBLEMS}session-ended` }))).toBe(false);
  });
});

describe("createQueryClient", () => {
  it("should send the user to the login page when a query finds the session ended", async () => {
    server.use(http.get("*/api/v1/members", () => problem(401, "session-ended", "Sua sessão foi encerrada.")));
    const queryClient = createQueryClient();

    render(
      <QueryClientProvider client={queryClient}>
        <MemoryRouter initialEntries={["/admin/membros"]}>
          <Routes>
            <Route element={<RequireAuth />}>
              <Route path="/admin/membros" element={<Members />} />
            </Route>
            <Route path="*" element={<CurrentPath />} />
          </Routes>
        </MemoryRouter>
      </QueryClientProvider>,
    );

    expect(await screen.findByText("Página /entrar")).toBeVisible();
    expect(queryClient.getQueryData(SESSION_KEY)).toBeNull();
    expect(queryClient.getQueryData(["members"])).toBeUndefined();
  });

  it("should keep the session when an action fails with wrong credentials", async () => {
    const queryClient = createQueryClient();
    queryClient.setQueryData(SESSION_KEY, companyAdminSession());
    const { result } = failingAction(queryClient, new ApiError(401, { type: "invalid-credentials" }));

    act(() => result.current.mutate());

    await waitFor(() => expect(result.current.isError).toBe(true));
    expect(queryClient.getQueryData(SESSION_KEY)).toEqual(companyAdminSession());
  });

  it("should end the session when an action finds the session ended", async () => {
    const queryClient = createQueryClient();
    queryClient.setQueryData(SESSION_KEY, companyAdminSession());
    const { result } = failingAction(queryClient, new ApiError(401, { type: "session-ended" }));

    act(() => result.current.mutate());

    await waitFor(() => expect(queryClient.getQueryData(SESSION_KEY)).toBeNull());
  });
});
