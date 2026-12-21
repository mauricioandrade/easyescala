import { describe, expect, it } from "vitest";
import { subscription } from "@/test/fixtures/admin";
import { ApiError } from "@/types/apiError";
import { errorMessage, SUBSCRIPTION_SUSPENDED } from "./apiErrors";
import { formatDate, formatDateTime } from "./formatDate";
import { withQuery } from "./queryString";
import { statusInfo } from "./statusLabels";
import { bannerMessage } from "./trialMessage";

describe("bannerMessage", () => {
  it.each([
    [12, "Teste grátis: 12 dias restantes"],
    [1, "Teste grátis: 1 dia restante"],
    [0, "Teste grátis: último dia"],
  ])("should count %i days left", (daysLeft, text) => {
    expect(bannerMessage(subscription({ trialDaysLeft: daysLeft }))?.text).toBe(text);
  });

  it("should warn about the suspension", () => {
    expect(bannerMessage(subscription({ status: "SUSPENDED" }))).toMatchObject({ tone: "danger" });
  });

  it("should show nothing for an active subscription", () => {
    expect(bannerMessage(subscription({ status: "ACTIVE", trialDaysLeft: undefined }))).toBeNull();
  });
});

describe("errorMessage", () => {
  it("should explain the suspension when any action is refused for it", () => {
    const error = new ApiError(403, { type: "https://easyescala.com.br/problems/subscription-suspended", detail: "x" });

    expect(errorMessage(error)).toBe(SUBSCRIPTION_SUSPENDED);
  });
});

describe("statusInfo", () => {
  it("should translate a known status", () => {
    expect(statusInfo("REVOKED")).toEqual({ label: "Cancelado", tone: "neutral" });
  });

  it("should fall back to the raw value for an unknown status", () => {
    expect(statusInfo("WHATEVER").label).toBe("WHATEVER");
  });
});

describe("formatDate", () => {
  it("should format a date in Brazilian style", () => {
    expect(formatDate("2027-01-02")).toBe("02/01/2027");
  });

  it("should show a dash when there is no date", () => {
    expect(formatDateTime(undefined)).toBe("—");
  });
});

describe("withQuery", () => {
  it("should skip undefined values", () => {
    expect(withQuery("/x", { a: 1, b: undefined, c: true })).toBe("/x?a=1&c=true");
  });

  it("should return the bare path when there are no values", () => {
    expect(withQuery("/x", {})).toBe("/x");
  });
});
