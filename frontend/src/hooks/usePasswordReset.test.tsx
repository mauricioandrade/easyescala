import { act, renderHook, waitFor } from "@testing-library/react";
import { http } from "msw";
import { describe, expect, it } from "vitest";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { createWrapper } from "@/test/renderWithProviders";
import { useRequestPasswordReset, useResetPassword, useResetToken } from "./usePasswordReset";

describe("useResetToken", () => {
  it("should be loading while the token is checked", () => {
    const { result } = renderHook(() => useResetToken("tok"), { wrapper: createWrapper() });

    expect(result.current.isPending).toBe(true);
  });

  it("should succeed when the token is valid", async () => {
    const { result } = renderHook(() => useResetToken("tok"), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
  });

  it("should fail when the token is invalid", async () => {
    server.use(http.get("*/api/v1/public/password-resets/:token", () => problem(404, "not-found", "x")));

    const { result } = renderHook(() => useResetToken("tok"), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.error).toMatchObject({ status: 404 }));
  });
});

describe("useRequestPasswordReset", () => {
  it("should succeed when the request is accepted", async () => {
    const { result } = renderHook(() => useRequestPasswordReset(), { wrapper: createWrapper() });

    act(() => result.current.mutate("maria@posto.com"));

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
  });
});

describe("useResetPassword", () => {
  it("should expose the reason when the password is weak", async () => {
    server.use(
      http.post("*/api/v1/public/password-resets/:token", () => problem(422, "weak-password", "Senha comum.")),
    );
    const { result } = renderHook(() => useResetPassword("tok"), { wrapper: createWrapper() });

    act(() => result.current.mutate("senha12345"));

    await waitFor(() => expect(result.current.error).toMatchObject({ message: "Senha comum." }));
  });
});
