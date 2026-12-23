import { describe, expect, it } from "vitest";
import { ApiError } from "@/types/apiError";
import {
  errorMessage, GENERIC_ERROR, INVALID_CREDENTIALS, isNotFound, loginErrorMessage, messageForType, STALE_DATA,
  TOO_MANY_ATTEMPTS,
} from "./apiErrors";

const tooMany = new ApiError(429, { detail: "Calma" });
const unauthorized = new ApiError(401, { detail: "E-mail ou senha incorretos." });
const weak = new ApiError(422, { type: "https://easyescala.com.br/problems/weak-password", detail: "Senha comum." });

describe("apiErrors", () => {
  it("should use the too many attempts message when the login is rate limited", () => {
    expect(loginErrorMessage(tooMany)).toBe(TOO_MANY_ATTEMPTS);
  });

  it("should use the generic credentials message when the login is unauthorized", () => {
    expect(loginErrorMessage(unauthorized)).toBe(INVALID_CREDENTIALS);
  });

  it("should explain that the access ended when the user has no active company left", () => {
    const ended = new ApiError(401, {
      type: "https://easyescala.com.br/problems/access-ended",
      detail: "Seu acesso ao EasyEscala foi encerrado. Fale com a sua empresa.",
    });

    expect(loginErrorMessage(ended)).toBe("Seu acesso ao EasyEscala foi encerrado. Fale com a sua empresa.");
  });

  it("should use the generic message when the login fails for an unknown reason", () => {
    expect(loginErrorMessage(new Error("network"))).toBe(GENERIC_ERROR);
  });

  it("should use the server detail when it is an api error", () => {
    expect(errorMessage(weak)).toBe("Senha comum.");
  });

  it("should use the too many attempts message for any rate limited request", () => {
    expect(errorMessage(tooMany)).toBe(TOO_MANY_ATTEMPTS);
  });

  it("should use the generic message when the error is not from the api", () => {
    expect(errorMessage("boom")).toBe(GENERIC_ERROR);
  });

  it("should return the message only when the problem type matches", () => {
    expect(messageForType(weak, "weak-password")).toBe("Senha comum.");
    expect(messageForType(weak, "other")).toBeUndefined();
  });

  it("should recognize a not found error", () => {
    expect(isNotFound(new ApiError(404, {}))).toBe(true);
    expect(isNotFound(weak)).toBe(false);
  });

  it("should ask to reload when the data changed meanwhile", () => {
    const error = new ApiError(412, { type: "stale-version", detail: "Detalhe do servidor" });

    expect(errorMessage(error)).toBe(STALE_DATA);
  });
});
