import { z } from "zod";
import { newPasswordShape, PASSWORDS_MATCH, passwordsMatch } from "./passwordRules";

export const TERMS_REQUIRED = "Para continuar, aceite os termos de uso e a política de privacidade.";

const acceptTerms = z.boolean().refine((accepted) => accepted, TERMS_REQUIRED);

export const newAccountSchema = z.object({ ...newPasswordShape, acceptTerms }).refine(passwordsMatch, PASSWORDS_MATCH);

export const existingAccountSchema = z.object({ newPassword: z.string(), confirmPassword: z.string(), acceptTerms });

export type AcceptInvitationValues = z.infer<typeof newAccountSchema>;

export const INVITATION_FIELD_ERRORS = [
  { type: "weak-password", field: "newPassword" },
  { type: "terms-not-accepted", field: "acceptTerms" },
] as const;
