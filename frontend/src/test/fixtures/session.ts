import type { CompanyRole, Session } from "@/types/session";

export const COMPANY_A = "11111111-1111-4111-8111-111111111111";
export const COMPANY_B = "22222222-2222-4222-8222-222222222222";

export function companyAdminSession(overrides: Partial<Session> = {}): Session {
  return {
    user: { id: "u-1", name: "Maria Souza", email: "maria@posto.com", platformAdmin: false },
    memberships: [{ companyId: COMPANY_A, companyName: "Posto Itobi", role: "COMPANY_ADMIN" }],
    activeCompanyId: COMPANY_A,
    ...overrides,
  };
}

export function sessionWithRole(role: CompanyRole): Session {
  return companyAdminSession({ memberships: [{ companyId: COMPANY_A, companyName: "Posto Itobi", role }] });
}

export function multiCompanySession(): Session {
  return companyAdminSession({
    memberships: [
      { companyId: COMPANY_A, companyName: "Posto Itobi", role: "COMPANY_ADMIN" },
      { companyId: COMPANY_B, companyName: "Posto Centro", role: "COMPANY_ADMIN" },
    ],
    activeCompanyId: undefined,
  });
}

export function platformAdminSession(): Session {
  return {
    user: { id: "p-1", name: "Admin Plataforma", email: "admin@easyescala.com.br", platformAdmin: true },
    memberships: [],
  };
}
