import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http } from "msw";
import { describe, expect, it } from "vitest";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { renderWithProviders } from "@/test/renderWithProviders";
import { ChangePasswordView, PASSWORD_CHANGED_MESSAGE } from "./ChangePasswordView";

async function change(current: string, next: string) {
  await userEvent.type(screen.getByLabelText("Senha atual"), current);
  await userEvent.type(screen.getByLabelText("Nova senha"), next);
  await userEvent.type(screen.getByLabelText("Confirme a nova senha"), next);
  await userEvent.click(screen.getByRole("button", { name: "Salvar nova senha" }));
}

describe("ChangePasswordView", () => {
  it("should confirm and clear the form when the password is changed", async () => {
    renderWithProviders(<ChangePasswordView />);

    await change("antiga-senha", "girassol-na-janela");

    expect(await screen.findByRole("status")).toHaveTextContent(PASSWORD_CHANGED_MESSAGE);
    expect(screen.getByLabelText("Senha atual")).toHaveValue("");
  });

  it("should show the error on the current password when it is wrong", async () => {
    server.use(
      http.put("*/api/v1/auth/password", () => problem(422, "wrong-current-password", "Senha atual incorreta.")),
    );
    renderWithProviders(<ChangePasswordView />);

    await change("errada-mesmo", "girassol-na-janela");

    expect(await screen.findByLabelText("Senha atual")).toHaveAccessibleDescription("Senha atual incorreta.");
  });

  it("should show a general error when the server fails", async () => {
    server.use(http.put("*/api/v1/auth/password", () => problem(500, "internal", "Erro inesperado.")));
    renderWithProviders(<ChangePasswordView />);

    await change("antiga-senha", "girassol-na-janela");

    expect(await screen.findByRole("alert")).toHaveTextContent("Erro inesperado.");
  });
});
