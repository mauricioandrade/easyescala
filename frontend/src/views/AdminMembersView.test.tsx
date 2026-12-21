import { screen, waitFor, within } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { delay, http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { invitation, member, page } from "@/test/fixtures/admin";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { renderWithProviders } from "@/test/renderWithProviders";
import { AdminMembersView } from "./AdminMembersView";

async function openInvitations() {
  await userEvent.click(screen.getByRole("tab", { name: "Convites" }));
}

describe("AdminMembersView admins tab", () => {
  it("should show the loading state while the admins load", async () => {
    server.use(http.get("*/api/v1/members", async () => {
      await delay("infinite");
      return HttpResponse.json(page([]));
    }));

    renderWithProviders(<AdminMembersView />);

    expect(screen.getByRole("status")).toHaveTextContent("Carregando");
  });

  it("should list the admins with their status", async () => {
    server.use(http.get("*/api/v1/members", () =>
      HttpResponse.json(page([member(), member({ id: "m-2", name: "João Reis", status: "INACTIVE" })]))));

    renderWithProviders(<AdminMembersView />);

    const row = (await screen.findByText("João Reis")).closest("tr");
    expect(row).not.toBeNull();
    expect(within(row as HTMLElement).getByText("Inativo")).toBeVisible();
    expect(within(row as HTMLElement).getByRole("button", { name: "Reativar João Reis" })).toBeVisible();
  });

  it("should show the empty state when there are no admins", async () => {
    server.use(http.get("*/api/v1/members", () => HttpResponse.json(page([]))));

    renderWithProviders(<AdminMembersView />);

    expect(await screen.findByText("Nenhum administrador encontrado.")).toBeVisible();
  });

  it("should show the error state with retry when loading fails", async () => {
    server.use(http.get("*/api/v1/members", () => new HttpResponse(null, { status: 500 })));

    renderWithProviders(<AdminMembersView />);

    expect(await screen.findByRole("button", { name: "Tentar de novo" })).toBeVisible();
  });

  it("should refuse to deactivate the last active admin with the server message", async () => {
    server.use(http.patch("*/api/v1/members/:id", () =>
      problem(422, "last-active-admin", "A empresa precisa de pelo menos um administrador ativo.")));
    renderWithProviders(<AdminMembersView />);

    await userEvent.click(await screen.findByRole("button", { name: "Desativar Maria Souza" }));
    await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Desativar" }));

    expect(await screen.findByRole("alert"))
      .toHaveTextContent("A empresa precisa de pelo menos um administrador ativo.");
  });

  it("should deactivate an admin after confirmation", async () => {
    let body: unknown;
    server.use(http.patch("*/api/v1/members/:id", async ({ request }) => {
      body = await request.json();
      return HttpResponse.json(member({ status: "INACTIVE" }));
    }));
    renderWithProviders(<AdminMembersView />);

    await userEvent.click(await screen.findByRole("button", { name: "Desativar Maria Souza" }));
    expect(screen.getByRole("dialog")).toHaveTextContent("as sessões abertas são encerradas");
    await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Desativar" }));

    expect(body).toEqual({ status: "INACTIVE" });
  });

  it("should explain the suspension when the subscription is suspended", async () => {
    server.use(
      http.patch("*/api/v1/members/:id", () => problem(403, "subscription-suspended", "Assinatura suspensa.")),
    );
    renderWithProviders(<AdminMembersView />);

    await userEvent.click(await screen.findByRole("button", { name: "Desativar Maria Souza" }));
    await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Desativar" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Assinatura suspensa. Fale com o suporte");
  });

  it("should reactivate an inactive admin after confirmation", async () => {
    let body: unknown;
    server.use(
      http.get("*/api/v1/members", () => HttpResponse.json(page([member({ status: "INACTIVE" })]))),
      http.patch("*/api/v1/members/:id", async ({ request }) => {
        body = await request.json();
        return HttpResponse.json(member());
      }),
    );
    renderWithProviders(<AdminMembersView />);

    await userEvent.click(await screen.findByRole("button", { name: "Reativar Maria Souza" }));
    await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Reativar" }));

    await expect.poll(() => body).toEqual({ status: "ACTIVE" });
  });

  it("should close the confirmation without changing anything when going back", async () => {
    let called = false;
    server.use(http.patch("*/api/v1/members/:id", () => {
      called = true;
      return HttpResponse.json(member());
    }));
    renderWithProviders(<AdminMembersView />);

    await userEvent.click(await screen.findByRole("button", { name: "Desativar Maria Souza" }));
    await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Voltar" }));

    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(called).toBe(false);
  });

  it("should move to the next page of admins", async () => {
    const pages: (string | null)[] = [];
    server.use(http.get("*/api/v1/members", ({ request }) => {
      pages.push(new URL(request.url).searchParams.get("page"));
      return HttpResponse.json(page([member()], { totalPages: 2 }));
    }));
    renderWithProviders(<AdminMembersView />);

    await userEvent.click(await screen.findByRole("button", { name: "Próxima" }));

    await expect.poll(() => pages).toContain("1");
  });
});

describe("AdminMembersView invitations tab", () => {
  it("should list the invitations with their actions", async () => {
    renderWithProviders(<AdminMembersView />);

    await openInvitations();

    expect(await screen.findByRole("button", { name: "Reenviar convite de Ana Lima" })).toBeVisible();
    expect(screen.getByRole("tabpanel")).toHaveTextContent("Pendente");
  });

  it("should show the empty state when no invitation was sent", async () => {
    server.use(http.get("*/api/v1/invitations", () => HttpResponse.json(page([]))));
    renderWithProviders(<AdminMembersView />);

    await openInvitations();

    expect(await screen.findByText("Nenhum convite enviado ainda.")).toBeVisible();
  });

  it("should invite an admin and close the dialog", async () => {
    let body: unknown;
    server.use(http.post("*/api/v1/invitations", async ({ request }) => {
      body = await request.json();
      return HttpResponse.json(invitation({ id: "i-2", name: "Carla", email: "carla@posto.com" }), { status: 201 });
    }));
    renderWithProviders(<AdminMembersView />);
    await openInvitations();

    await userEvent.click(screen.getByRole("button", { name: "Convidar admin" }));
    await userEvent.type(screen.getByLabelText("Nome"), "Carla");
    await userEvent.type(screen.getByLabelText("E-mail"), "carla@posto.com");
    await userEvent.click(screen.getByRole("button", { name: "Enviar convite" }));

    expect(body).toEqual({ name: "Carla", email: "carla@posto.com", role: "COMPANY_ADMIN" });
    await screen.findByRole("button", { name: "Convidar admin" });
    expect(screen.queryByRole("dialog")).not.toBeInTheDocument();
  });

  it("should show the conflict inside the dialog when an invitation is already pending", async () => {
    server.use(http.post("*/api/v1/invitations", () =>
      problem(409, "invitation-pending", "Já existe um convite pendente para este e-mail.")));
    renderWithProviders(<AdminMembersView />);
    await openInvitations();

    await userEvent.click(screen.getByRole("button", { name: "Convidar admin" }));
    await userEvent.type(screen.getByLabelText("Nome"), "Ana");
    await userEvent.type(screen.getByLabelText("E-mail"), "ana@posto.com");
    await userEvent.click(screen.getByRole("button", { name: "Enviar convite" }));

    expect(await within(screen.getByRole("dialog")).findByRole("alert"))
      .toHaveTextContent("Já existe um convite pendente para este e-mail.");
  });

  it("should resend an invitation", async () => {
    let resentId: unknown;
    server.use(http.post("*/api/v1/invitations/:id/resend", ({ params }) => {
      resentId = params.id;
      return HttpResponse.json(invitation());
    }));
    renderWithProviders(<AdminMembersView />);
    await openInvitations();

    await userEvent.click(await screen.findByRole("button", { name: "Reenviar convite de Ana Lima" }));

    await expect.poll(() => resentId).toBe("i-1");
  });

  it("should cancel an invitation after confirmation", async () => {
    let revokedId: unknown;
    server.use(http.delete("*/api/v1/invitations/:id", ({ params }) => {
      revokedId = params.id;
      return new HttpResponse(null, { status: 204 });
    }));
    renderWithProviders(<AdminMembersView />);
    await openInvitations();

    await userEvent.click(await screen.findByRole("button", { name: "Cancelar convite de Ana Lima" }));
    await userEvent.click(within(screen.getByRole("dialog")).getByRole("button", { name: "Cancelar convite" }));

    await expect.poll(() => revokedId).toBe("i-1");
  });

  it("should show the reason when an action on an invitation fails", async () => {
    server.use(http.post("*/api/v1/invitations/:id/resend", () =>
      problem(422, "invitation-not-pending", "Este convite não está mais pendente.")));
    renderWithProviders(<AdminMembersView />);
    await openInvitations();

    await userEvent.click(await screen.findByRole("button", { name: "Reenviar convite de Ana Lima" }));

    expect(await screen.findByRole("alert")).toHaveTextContent("Este convite não está mais pendente.");
  });
});
