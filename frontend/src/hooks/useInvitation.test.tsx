import { act, renderHook, waitFor } from "@testing-library/react";
import { http } from "msw";
import { describe, expect, it } from "vitest";
import { companyAdminSession } from "@/test/fixtures/session";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { createTestQueryClient, createWrapper } from "@/test/renderWithProviders";
import { useAcceptInvitation } from "./useAcceptInvitation";
import { useInvitation } from "./useInvitation";
import { SESSION_KEY } from "./useSession";

const REQUEST = {
  password: "girassol-na-janela",
  acceptTerms: true,
  termsVersion: "2026-12",
  privacyVersion: "2026-12",
};

describe("useInvitation", () => {
  it("should be loading while the invitation is fetched", () => {
    const { result } = renderHook(() => useInvitation("tok"), { wrapper: createWrapper() });

    expect(result.current.isPending).toBe(true);
  });

  it("should return the preview when the invitation is valid", async () => {
    const { result } = renderHook(() => useInvitation("tok"), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.data?.inviteeName).toBe("Ana Lima"));
  });

  it("should expose the error when the invitation is invalid", async () => {
    server.use(http.get("*/api/v1/public/invitations/:token", () => problem(404, "invitation-invalid", "Inválido.")));

    const { result } = renderHook(() => useInvitation("tok"), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.error).toMatchObject({ status: 404 }));
  });
});

describe("useAcceptInvitation", () => {
  it("should store the new session when the invitation is accepted", async () => {
    const queryClient = createTestQueryClient();
    const { result } = renderHook(() => useAcceptInvitation("tok"), { wrapper: createWrapper(queryClient) });

    act(() => result.current.mutate(REQUEST));

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(queryClient.getQueryData(SESSION_KEY)).toEqual(companyAdminSession());
  });

  it("should expose the reason when the password is weak", async () => {
    server.use(http.post("*/api/v1/public/invitations/:token/accept", () => problem(422, "weak-password", "Comum.")));
    const { result } = renderHook(() => useAcceptInvitation("tok"), { wrapper: createWrapper() });

    act(() => result.current.mutate(REQUEST));

    await waitFor(() => expect(result.current.error).toMatchObject({ type: "weak-password" }));
  });
});
