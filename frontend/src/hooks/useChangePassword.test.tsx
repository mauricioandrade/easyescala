import { act, renderHook, waitFor } from "@testing-library/react";
import { http } from "msw";
import { describe, expect, it } from "vitest";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { createWrapper } from "@/test/renderWithProviders";
import { useChangePassword } from "./useChangePassword";

const REQUEST = { currentPassword: "antiga-senha", newPassword: "nova-senha-forte" };

describe("useChangePassword", () => {
  it("should succeed when the server accepts the new password", async () => {
    const { result } = renderHook(() => useChangePassword(), { wrapper: createWrapper() });

    act(() => result.current.mutate(REQUEST));

    await waitFor(() => expect(result.current.isSuccess).toBe(true));
  });

  it("should expose the error when the current password is wrong", async () => {
    server.use(
      http.put("*/api/v1/auth/password", () => problem(422, "wrong-current-password", "Senha atual incorreta.")),
    );
    const { result } = renderHook(() => useChangePassword(), { wrapper: createWrapper() });

    act(() => result.current.mutate(REQUEST));

    await waitFor(() => expect(result.current.error).toMatchObject({ type: "wrong-current-password" }));
  });
});
