import { screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { server } from "@/test/mocks/server";
import { problem } from "@/test/mocks/problem";
import { renderWithProviders } from "@/test/renderWithProviders";
import { ForgotPasswordView, RESET_SENT_MESSAGE } from "./ForgotPasswordView";

async function requestFor(email: string) {
  await userEvent.type(screen.getByLabelText("E-mail"), email);
  await userEvent.click(screen.getByRole("button", { name: "Enviar link" }));
}

describe("ForgotPasswordView", () => {
  it("should show the neutral message when the email has an account", async () => {
    renderWithProviders(<ForgotPasswordView />);

    await requestFor("maria@posto.com");

    expect(await screen.findByRole("status")).toHaveTextContent(RESET_SENT_MESSAGE);
  });

  it("should show the same neutral message when the email has no account", async () => {
    server.use(http.post("*/api/v1/public/password-resets", () => new HttpResponse(null, { status: 202 })));
    renderWithProviders(<ForgotPasswordView />);

    await requestFor("ninguem@posto.com");

    expect(await screen.findByRole("status")).toHaveTextContent(RESET_SENT_MESSAGE);
  });

  it("should ask to wait when there were too many requests", async () => {
    server.use(http.post("*/api/v1/public/password-resets", () => problem(429, "too-many-requests", "x")));
    renderWithProviders(<ForgotPasswordView />);

    await requestFor("maria@posto.com");

    expect(await screen.findByRole("alert")).toHaveTextContent("Muitas tentativas");
  });
});
