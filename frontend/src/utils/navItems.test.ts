import { describe, expect, it } from "vitest";
import { companyAdminSession, multiCompanySession, platformAdminSession } from "@/test/fixtures/session";
import { navItemsFor } from "./navItems";

function labels(items: { label: string }[]): string[] {
  return items.map((item) => item.label);
}

describe("navItemsFor", () => {
  it("should show companies and password to the platform admin", () => {
    expect(labels(navItemsFor(platformAdminSession()))).toEqual(["Empresas", "Trocar senha"]);
  });

  it("should show start and password to a single-company admin", () => {
    expect(labels(navItemsFor(companyAdminSession()))).toEqual(["Início", "Trocar senha"]);
  });

  it("should offer the company switch when the user has several companies", () => {
    expect(labels(navItemsFor(multiCompanySession()))).toContain("Trocar empresa");
  });
});
