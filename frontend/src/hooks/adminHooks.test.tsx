import { act, renderHook, waitFor } from "@testing-library/react";
import { http } from "msw";
import { describe, expect, it } from "vitest";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { createWrapper } from "@/test/renderWithProviders";
import { useCreateInvitation, useInvitations, useResendInvitation, useRevokeInvitation } from "./useInvitations";
import { useMembers, useUpdateMemberStatus } from "./useMembers";
import { useMarkNotificationRead, useUnreadNotifications } from "./useNotifications";
import { useSubscription } from "./useSubscription";

describe("useMembers", () => {
  it("should return the admins page", async () => {
    const { result } = renderHook(() => useMembers(0), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.data?.content[0]?.name).toBe("Maria Souza"));
  });

  it("should expose the reason when the status change is refused", async () => {
    server.use(http.patch("*/api/v1/members/:id", () => problem(422, "last-active-admin", "Precisa de um admin.")));
    const { result } = renderHook(() => useUpdateMemberStatus(), { wrapper: createWrapper() });

    act(() => result.current.mutate({ id: "m-1", status: "INACTIVE" }));

    await waitFor(() => expect(result.current.error).toMatchObject({ type: "last-active-admin" }));
  });
});

describe("useInvitations", () => {
  it("should be loading before the invitations arrive", () => {
    const { result } = renderHook(() => useInvitations(0), { wrapper: createWrapper() });

    expect(result.current.isPending).toBe(true);
  });

  it("should create, resend and revoke invitations", async () => {
    const wrapper = createWrapper();
    const create = renderHook(() => useCreateInvitation(), { wrapper });
    const resend = renderHook(() => useResendInvitation(), { wrapper });
    const revoke = renderHook(() => useRevokeInvitation(), { wrapper });

    act(() => create.result.current.mutate({ name: "Ana", email: "ana@posto.com", role: "COMPANY_ADMIN" }));
    act(() => resend.result.current.mutate("i-1"));
    act(() => revoke.result.current.mutate("i-1"));

    await waitFor(() => expect(create.result.current.isSuccess).toBe(true));
    await waitFor(() => expect(resend.result.current.isSuccess).toBe(true));
    await waitFor(() => expect(revoke.result.current.isSuccess).toBe(true));
  });
});

describe("useSubscription", () => {
  it("should not ask for the subscription when disabled", () => {
    const { result } = renderHook(() => useSubscription(false), { wrapper: createWrapper() });

    expect(result.current.fetchStatus).toBe("idle");
  });

  it("should return the subscription when enabled", async () => {
    const { result } = renderHook(() => useSubscription(true), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.data?.status).toBe("TRIAL"));
  });
});

describe("useNotifications", () => {
  it("should return the unread page", async () => {
    const { result } = renderHook(() => useUnreadNotifications(), { wrapper: createWrapper() });

    await waitFor(() => expect(result.current.data?.totalElements).toBe(0));
  });

  it("should mark a notification as read", async () => {
    const { result } = renderHook(() => useMarkNotificationRead(), { wrapper: createWrapper() });

    act(() => result.current.mutate("n-1"));

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
  });
});
