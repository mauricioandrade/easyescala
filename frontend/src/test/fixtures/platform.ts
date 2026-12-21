import type { CompanyDetail, CompanySummary, SubscriptionChange } from "@/types/platform";

export const COMPANY_ID = "c-10";
export const COMPANY_ETAG = '"3"';

export function companySummary(overrides: Partial<CompanySummary> = {}): CompanySummary {
  return {
    id: COMPANY_ID,
    cnpj: "12345678000195",
    legalName: "Posto Itobi Ltda",
    tradeName: "Posto Itobi",
    status: "TRIAL",
    plan: "Básico",
    maxActiveEmployees: 25,
    trialEndsOn: "2027-01-20",
    activeEmployees: 8,
    firstAdminInvitationStatus: "PENDING",
    ...overrides,
  };
}

export function companyDetail(overrides: Partial<CompanyDetail> = {}): CompanyDetail {
  return {
    id: COMPANY_ID,
    cnpj: "12345678000195",
    legalName: "Posto Itobi Ltda",
    tradeName: "Posto Itobi",
    state: "PE",
    city: "Recife",
    createdAt: "2026-12-21T12:00:00Z",
    status: "TRIAL",
    plan: "Básico",
    maxActiveEmployees: 25,
    trialEndsOn: "2027-01-20",
    trialDaysLeft: 30,
    activeEmployees: 8,
    firstAdminInvitation: {
      id: "i-9",
      name: "Rita Alves",
      email: "rita@itobi.com",
      status: "PENDING",
      createdAt: "2026-12-21T12:00:00Z",
      expiresAt: "2026-12-24T12:00:00Z",
    },
    ...overrides,
  };
}

export function subscriptionChange(overrides: Partial<SubscriptionChange> = {}): SubscriptionChange {
  return {
    changedAt: "2026-12-21T13:00:00Z",
    changedBy: "u-1",
    changedByName: "Paula Plataforma",
    changes: { status: { from: "TRIAL", to: "ACTIVE" }, maxActiveEmployees: { from: 25, to: 40 } },
    note: "Contrato assinado.",
    ...overrides,
  };
}
