import { renderHook, waitFor } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { createWrapper } from "@/test/renderWithProviders";
import { useAuthenticatedSession, useSession } from "./useSession";

describe("useSession", () => {
  it("should be loading before the session arrives", () => {
    const { result } = renderHook(() => useSession(), { wrapper: createWrapper() });

    expect(result.current.isLoading).toBe(true);
  });

  it("should return the session when the user is logged in", async () => {
    const { result } = renderHook(() => useSession(), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.session?.user.email).toBe("maria@posto.com"));
  });

  it("should return no session when the user is not logged in", async () => {
    server.use(http.get("*/api/v1/auth/session", () => problem(401, "unauthenticated", "Entre.")));

    const { result } = renderHook(() => useSession(), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.isLoading).toBe(false));
    expect(result.current.session).toBeNull();
  });

  it("should expose the error when the session request fails", async () => {
    server.use(http.get("*/api/v1/auth/session", () => new HttpResponse(null, { status: 500 })));

    const { result } = renderHook(() => useSession(), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.error).not.toBeNull());
  });
});

describe("useAuthenticatedSession", () => {
  it("should throw when used without a loaded session", () => {
    expect(() => renderHook(() => useAuthenticatedSession(), { wrapper: createWrapper() })).toThrow(/RequireAuth/);
  });
});
