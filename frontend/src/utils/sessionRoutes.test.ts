import { describe, expect, it } from "vitest";
import { companyAdminSession, COMPANY_A, multiCompanySession, platformAdminSession } from "@/test/fixtures/session";
import { activeMembership, homePathFor } from "./sessionRoutes";

describe("homePathFor", () => {
  it("should send the platform admin to the platform area", () => {
    expect(homePathFor(platformAdminSession())).toBe("/plataforma");
  });

  it("should send a user with an active company to the start page", () => {
    expect(homePathFor(companyAdminSession())).toBe("/");
  });

  it("should send a user without an active company to the company choice", () => {
    expect(homePathFor(multiCompanySession())).toBe("/escolher-empresa");
  });
});

describe("activeMembership", () => {
  it("should return the membership of the active company", () => {
    expect(activeMembership(companyAdminSession())?.companyId).toBe(COMPANY_A);
  });

  it("should return undefined when there is no active company", () => {
    expect(activeMembership(multiCompanySession())).toBeUndefined();
  });
});
