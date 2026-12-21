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

  it("should show start, admins and password to a single-company admin", () => {
    expect(labels(navItemsFor(companyAdminSession()))).toEqual(["Início", "Administradores", "Trocar senha"]);
  });

  it("should hide the admins page from a manager", () => {
    const session = companyAdminSession({
      memberships: [{ companyId: "c-1", companyName: "Posto", role: "MANAGER" }],
      activeCompanyId: "c-1",
    });

    expect(labels(navItemsFor(session))).not.toContain("Administradores");
  });

  it("should offer the company switch when the user has several companies", () => {
    expect(labels(navItemsFor(multiCompanySession()))).toContain("Trocar empresa");
  });
});
