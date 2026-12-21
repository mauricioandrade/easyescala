import { act, renderHook, waitFor } from "@testing-library/react";
import { describe, expect, it } from "vitest";
import { companyAdminSession } from "@/test/fixtures/session";
import { createTestQueryClient, createWrapper } from "@/test/renderWithProviders";
import { useLogout } from "./useLogout";
import { SESSION_KEY } from "./useSession";

describe("useLogout", () => {
  it("should clear the session when logging out", async () => {
    const queryClient = createTestQueryClient();
    queryClient.setQueryData(SESSION_KEY, companyAdminSession());
    const { result } = renderHook(() => useLogout(), { wrapper: createWrapper(queryClient) });

    act(() => result.current.mutate());

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
    expect(queryClient.getQueryData(SESSION_KEY)).toBeNull();
  });
});
