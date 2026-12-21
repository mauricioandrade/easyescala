import type { InvitationStatus, SubscriptionStatus } from "./admin";

export type CompanySummary = {
  id: string;
  cnpj: string;
  legalName: string;
  tradeName?: string;
  status?: SubscriptionStatus;
  plan?: string;
  maxActiveEmployees?: number;
  trialEndsOn?: string;
  activeEmployees: number;
  firstAdminInvitationStatus?: InvitationStatus;
};

export type AdminInvitationInfo = {
  id: string;
  name: string;
  email: string;
  status: InvitationStatus;
  createdAt: string;
  expiresAt?: string;
};

export type CompanyDetail = Omit<CompanySummary, "firstAdminInvitationStatus"> & {
  state: string;
  city: string;
  createdAt: string;
  trialDaysLeft?: number;
  firstAdminInvitation?: AdminInvitationInfo;
};

export type VersionedCompany = { company: CompanyDetail; etag: string | null };

export type FieldChange = { from?: unknown; to?: unknown };

export type SubscriptionChange = {
  changedAt: string;
  changedBy?: string;
  changedByName?: string;
  changes: Record<string, FieldChange>;
  note?: string;
};

export type CompanyFilter = { status?: SubscriptionStatus; q?: string; page: number };
