import { screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http } from "msw";
import { describe, expect, it } from "vitest";
import { invitation } from "@/test/fixtures/admin";
import { captureRequests } from "@/test/mocks/capture";
import { problem } from "@/test/mocks/problem";
import { server } from "@/test/mocks/server";
import { renderWithProviders } from "@/test/renderWithProviders";
import { ManagersView } from "./ManagersView";

async function fillInvite() {
  await userEvent.click(screen.getByRole("button", { name: "Convidar gestor" }));
  await userEvent.type(screen.getByLabelText("Nome"), "Carlos Melo");
  await userEvent.type(screen.getByLabelText("E-mail"), "carlos@posto.com");
}

describe("ManagersView invitation", () => {
  it("should block an invitation without departments", async () => {
    const calls = captureRequests("post", "*/api/v1/invitations", invitation());
    renderWithProviders(<ManagersView />);

    await fillInvite();
    await userEvent.click(screen.getByRole("button", { name: "Enviar convite" }));

    expect(await screen.findByText("Escolha pelo menos um setor.")).toBeVisible();
    expect(calls).toHaveLength(0);
  });

  it("should invite a manager with the chosen departments", async () => {
    const calls = captureRequests("post", "*/api/v1/invitations", invitation());
    renderWithProviders(<ManagersView />);

    await fillInvite();
    await userEvent.click(await screen.findByRole("checkbox", { name: "Posto Centro · Pista" }));
    await userEvent.click(screen.getByRole("button", { name: "Enviar convite" }));

    await waitFor(() => expect(screen.queryByRole("dialog")).not.toBeInTheDocument());
    expect(calls[0]?.body).toEqual({
      name: "Carlos Melo", email: "carlos@posto.com", departmentIds: ["d-1"], role: "MANAGER",
    });
  });

  it("should show on the e-mail field that the person already has access", async () => {
    server.use(http.post("*/api/v1/invitations", () =>
      problem(409, "already-member", "Esta pessoa já tem acesso à empresa.")));
    renderWithProviders(<ManagersView />);

    await fillInvite();
    await userEvent.click(await screen.findByRole("checkbox", { name: "Posto Centro · Pista" }));
    await userEvent.click(screen.getByRole("button", { name: "Enviar convite" }));

    expect(await screen.findByText("Esta pessoa já tem acesso à empresa.")).toBeVisible();
    expect(screen.getByLabelText("E-mail")).toHaveAttribute("aria-invalid", "true");
  });
});
