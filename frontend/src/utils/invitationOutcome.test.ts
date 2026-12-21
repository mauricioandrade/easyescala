import { describe, expect, it } from "vitest";
import { ApiError } from "@/types/apiError";
import { invitationOutcome } from "./invitationOutcome";

function apiError(status: number, type: string): ApiError {
  return new ApiError(status, { type: `https://easyescala.com.br/problems/${type}`, detail: "x" });
}

describe("invitationOutcome", () => {
  it.each([
    ["no error", undefined, "none"],
    ["an invalid invitation", apiError(404, "invitation-invalid"), "invalid"],
    ["an expired invitation", apiError(410, "invitation-expired"), "expired"],
    ["an existing account without login", apiError(401, "login-required"), "login-required"],
    ["a weak password", apiError(422, "weak-password"), "field"],
    ["terms not accepted", apiError(422, "terms-not-accepted"), "field"],
    ["outdated terms", apiError(422, "outdated-terms-version"), "failed"],
    ["a network failure", new Error("offline"), "failed"],
  ])("should classify %s", (_description, error, expected) => {
    expect(invitationOutcome(error)).toBe(expected);
  });
});
