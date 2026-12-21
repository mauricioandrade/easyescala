import { act, renderHook, waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { http } from "msw";
import { platformAdminSession } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { createTestQueryClient, createWrapper } from "@/test/renderWithProviders";
import { useLogin } from "./useLogin";
import { SESSION_KEY } from "./useSession";

describe("useLogin", () => {
  it("should store the returned session when the login succeeds", async () => {
    server.use(http.post("*/api/v1/auth/login", () => Response.json(platformAdminSession())));
    const queryClient = createTestQueryClient();
    const { result } = renderHook(() => useLogin(), { wrapper: createWrapper(queryClient) });

    act(() => result.current.mutate({ email: "admin@easyescala.com.br", password: "x" }));

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(queryClient.getQueryData(SESSION_KEY)).toEqual(platformAdminSession());
  });

  it("should expose the error when the credentials are wrong", async () => {
    server.use(
      http.post("*/api/v1/auth/login", () => problem(401, "invalid-credentials", "E-mail ou senha incorretos.")),
    );
    const { result } = renderHook(() => useLogin(), { wrapper: createWrapper() });

    act(() => result.current.mutate({ email: "x@y.com", password: "x" }));

    await waitFor(() => expect(result.current.error).toMatchObject({ status: 401 }));
  });
});
