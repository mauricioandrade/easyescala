import { z } from "zod";

export const MIN_PASSWORD_LENGTH = 10;
export const PASSWORD_RULES_TEXT = `Use pelo menos ${MIN_PASSWORD_LENGTH} caracteres. Evite senhas comuns.`;
export const WEAK_PASSWORD_TYPE = "weak-password";

export const newPasswordSchema = z
  .string()
  .min(MIN_PASSWORD_LENGTH, `A senha precisa ter pelo menos ${MIN_PASSWORD_LENGTH} caracteres.`);

export const emailSchema = z.email("Informe um e-mail válido.");

export const PASSWORDS_MATCH = {
  path: ["confirmPassword"],
  message: "As senhas não conferem.",
};

export function passwordsMatch(values: { newPassword: string; confirmPassword: string }): boolean {
  return values.newPassword === values.confirmPassword;
}

export const newPasswordShape = { newPassword: newPasswordSchema, confirmPassword: z.string() };

export const newPasswordFormSchema = z.object(newPasswordShape).refine(passwordsMatch, PASSWORDS_MATCH);

export const changePasswordFormSchema = z
  .object({
    currentPassword: z.string().min(1, "Informe a senha atual."),
    newPassword: newPasswordSchema,
    confirmPassword: z.string(),
  })
  .refine(passwordsMatch, PASSWORDS_MATCH);

export type ChangePasswordValues = z.infer<typeof changePasswordFormSchema>;

export type NewPasswordValues = z.infer<typeof newPasswordFormSchema>;
