import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { notification, page } from "@/test/fixtures/admin";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { NotificationBell } from "./NotificationBell";

describe("NotificationBell", () => {
  it("should show how many notifications are unread", async () => {
    server.use(http.get("*/api/v1/notifications", () => HttpResponse.json(page([notification()]))));

    renderWithProviders(<NotificationBell />);

    expect(await screen.findByRole("button", { name: "Avisos: 1 não lidos" })).toBeVisible();
  });

  it("should list the notifications and mark one as read", async () => {
    let unread = [notification()];
    let markedId: unknown;
    server.use(
      http.get("*/api/v1/notifications", () => HttpResponse.json(page(unread))),
      http.post("*/api/v1/notifications/:id/read", ({ params }) => {
        markedId = params.id;
        unread = [];
        return new HttpResponse(null, { status: 204 });
      }),
    );
    renderWithProviders(<NotificationBell />);

    await userEvent.click(await screen.findByRole("button", { name: "Avisos: 1 não lidos" }));
    await userEvent.click(screen.getByRole("button", { name: "Marcar como lido" }));

    expect(markedId).toBe("n-1");
    expect(await screen.findByRole("button", { name: "Avisos: 0 não lidos" })).toBeVisible();
    expect(screen.getByText("Nenhum aviso novo.")).toBeVisible();
  });
});
