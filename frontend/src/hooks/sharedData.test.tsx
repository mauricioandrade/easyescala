import { renderHook, waitFor } from "@testing-library/react";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { member, page } from "@/test/fixtures/admin";
import { server } from "@/test/mocks/server";
import { createWrapper } from "@/test/renderWithProviders";
import { createQueryClient } from "@/utils/queryClient";
import { useMembers } from "./useMembers";

describe("shared data", () => {
  it("should refetch the managers when the screen opens again within the default stale time", async () => {
    const wrapper = createWrapper(createQueryClient());
    const first = renderHook(() => useMembers(0, "MANAGER"), { wrapper });
    await waitFor(() => expect(first.result.current.data?.content[0]?.name).toBe("Maria Souza"));
    first.unmount();
    server.use(http.get("*/api/v1/members", () => HttpResponse.json(page([member({ name: "João Lima" })]))));

    const second = renderHook(() => useMembers(0, "MANAGER"), { wrapper });

    await waitFor(() => expect(second.result.current.data?.content[0]?.name).toBe("João Lima"));
  });
});
