import { describe, expect, it } from "vitest";
import { changePasswordFormSchema, newPasswordFormSchema } from "./passwordRules";

describe("newPasswordFormSchema", () => {
  it("should reject a password shorter than 10 characters", () => {
    const result = newPasswordFormSchema.safeParse({ newPassword: "curta", confirmPassword: "curta" });

    expect(result.success).toBe(false);
  });

  it("should reject when the confirmation differs", () => {
    const result = newPasswordFormSchema.safeParse({ newPassword: "girassol-azul", confirmPassword: "girassol-verde" });

    expect(result.error?.issues[0]?.path).toEqual(["confirmPassword"]);
  });

  it("should accept a long matching password", () => {
    const result = newPasswordFormSchema.safeParse({ newPassword: "girassol-azul", confirmPassword: "girassol-azul" });

    expect(result.success).toBe(true);
  });
});

describe("changePasswordFormSchema", () => {
  it("should require the current password", () => {
    const result = changePasswordFormSchema.safeParse({
      currentPassword: "",
      newPassword: "girassol-azul",
      confirmPassword: "girassol-azul",
    });

    expect(result.error?.issues[0]?.path).toEqual(["currentPassword"]);
  });
});
