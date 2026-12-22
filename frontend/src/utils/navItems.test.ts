import { describe, expect, it } from "vitest";
import {
  companyAdminSession, multiCompanySession, platformAdminSession, sessionWithRole,
} from "@/test/fixtures/session";
import { navItemsFor } from "./navItems";

function labels(items: { label: string }[]): string[] {
  return items.map((item) => item.label);
}

describe("navItemsFor", () => {
  it("should show companies and password to the platform admin", () => {
    expect(labels(navItemsFor(platformAdminSession()))).toEqual(["Empresas", "Trocar senha"]);
  });

  it("should show the management pages to a company admin", () => {
    expect(labels(navItemsFor(companyAdminSession()))).toEqual(
      ["Estrutura", "Funcionários", "Gestores", "Administradores", "Trocar senha"],
    );
  });

  it("should show only employees to a manager", () => {
    expect(labels(navItemsFor(sessionWithRole("MANAGER")))).toEqual(["Funcionários", "Trocar senha"]);
  });

  it("should show only their own data to an employee", () => {
    expect(labels(navItemsFor(sessionWithRole("EMPLOYEE")))).toEqual(["Meus dados", "Trocar senha"]);
  });

  it("should offer the company switch when the user has several companies", () => {
    expect(labels(navItemsFor(multiCompanySession()))).toContain("Trocar empresa");
  });
});
