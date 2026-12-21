import { render, screen } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import { describe, expect, it } from "vitest";
import { PasswordField } from "./PasswordField";

const registration = {
  name: "password",
  onChange: async () => undefined,
  onBlur: async () => undefined,
  ref: () => undefined,
};

describe("PasswordField", () => {
  it("should show the password rules when asked to", () => {
    render(
      <PasswordField id="pw" label="Nova senha" autoComplete="new-password" registration={registration} showRules />,
    );

    expect(screen.getByLabelText("Nova senha")).toHaveAccessibleDescription(/pelo menos 10 caracteres/);
  });

  it("should mark the field invalid and describe the server error", () => {
    render(<PasswordField id="pw" label="Senha" autoComplete="new-password" registration={registration}
      error="Essa senha é muito comum." />);

    const input = screen.getByLabelText("Senha");

    expect(input).toHaveAttribute("aria-invalid", "true");
    expect(input).toHaveAccessibleDescription("Essa senha é muito comum.");
  });

  it("should reveal the password when the toggle is pressed", async () => {
    render(<PasswordField id="pw" label="Senha" autoComplete="current-password" registration={registration} />);

    await userEvent.click(screen.getByRole("button", { name: "Mostrar senha" }));

    expect(screen.getByLabelText("Senha")).toHaveAttribute("type", "text");
    expect(screen.getByRole("button", { name: "Mostrar senha" })).toHaveAttribute("aria-pressed", "true");
  });
});
