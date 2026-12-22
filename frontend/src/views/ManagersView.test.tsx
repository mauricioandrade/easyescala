import { screen, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { invitation, member, page } from "@/test/fixtures/admin";
import { captureRequests } from "@/test/mocks/capture";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { ManagersView } from "./ManagersView";

const MANAGER = member({
  id: "m-2", name: "Carlos Melo", role: "MANAGER", departments: [{ id: "d-1", name: "Pista" }],
});

function listManagers(...managers: ReturnType<typeof member>[]) {
  server.use(http.get("*/api/v1/members", () => HttpResponse.json(page(managers))));
}

describe("ManagersView states", () => {
  it("should show the loading state", () => {
    server.use(http.get("*/api/v1/members", async () => {
      await delay("infinite");
      return HttpResponse.json(page([]));
    }));

    renderWithProviders(<ManagersView />);

    expect(screen.getByRole("status")).toHaveTextContent("Carregando");
  });

  it("should list managers with their departments asking only for managers", async () => {
    const calls = captureRequests("get", "*/api/v1/members", page([MANAGER]));

    renderWithProviders(<ManagersView />);

    const row = (await screen.findByText("Carlos Melo")).closest("tr") as HTMLElement;
    expect(within(row).getByText("Pista")).toBeVisible();
    expect(calls[0]?.url.searchParams.get("role")).toBe("MANAGER");
  });

  it("should show the empty state", async () => {
    listManagers();

    renderWithProviders(<ManagersView />);

    expect(await screen.findByText(/Nenhum gestor ainda/)).toBeVisible();
  });

  it("should show the error state with retry", async () => {
    server.use(http.get("*/api/v1/members", () => new HttpResponse(null, { status: 500 })));

    renderWithProviders(<ManagersView />);

    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });

  it("should list only manager invitations on the invitations tab", async () => {
    const calls = captureRequests("get", "*/api/v1/invitations", page([invitation({ role: "MANAGER" })]));
    renderWithProviders(<ManagersView />);

    await userEvent.click(screen.getByRole("tab", { name: "Convites" }));

    expect(await screen.findByText("Ana Lima")).toBeVisible();
    expect(calls[0]?.url.searchParams.get("role")).toBe("MANAGER");
  });

  it("should send the chosen departments when editing a manager", async () => {
    listManagers(MANAGER);
    const calls = captureRequests("put", "*/api/v1/members/m-2/departments", MANAGER);
    server.use(http.get("*/api/v1/departments", () => HttpResponse.json([
      { id: "d-1", name: "Pista", establishmentId: "e-1", establishmentName: "Centro" },
      { id: "d-2", name: "Caixa", establishmentId: "e-1", establishmentName: "Centro" },
    ])));
    renderWithProviders(<ManagersView />);

    await userEvent.click(await screen.findByRole("button", { name: "Editar setores de Carlos Melo" }));
    expect(await screen.findByRole("checkbox", { name: "Centro · Pista" })).toBeChecked();
    await userEvent.click(screen.getByRole("checkbox", { name: "Centro · Caixa" }));
    await userEvent.click(screen.getByRole("button", { name: "Salvar" }));

    expect(calls[0]?.body).toEqual({ departmentIds: ["d-1", "d-2"] });
  });
});
