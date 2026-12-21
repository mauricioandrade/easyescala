import { ApiError } from "@/types/apiError";
import { isNotFound, messageForType } from "./apiErrors";
import { INVITATION_FIELD_ERRORS } from "./invitationRules";

export type InvitationOutcome = "none" | "invalid" | "expired" | "login-required" | "field" | "failed";

const GONE = 410;

export function invitationOutcome(error: unknown): InvitationOutcome {
  if (!error) return "none";
  if (isNotFound(error)) return "invalid";
  if (error instanceof ApiError && error.status === GONE) return "expired";
  if (error instanceof ApiError && error.hasType("login-required")) return "login-required";
  if (INVITATION_FIELD_ERRORS.some((rule) => messageForType(error, rule.type) !== undefined)) return "field";
  return "failed";
}
