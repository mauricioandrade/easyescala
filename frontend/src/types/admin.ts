import type { CompanyRole } from "./session";

export type MemberStatus = "ACTIVE" | "INACTIVE";

export type MemberDepartment = { id: string; name: string };

export type Member = {
  id: string;
  userId: string;
  name: string;
  email: string;
  role: CompanyRole;
  status: MemberStatus;
  departments?: MemberDepartment[];
};

export type InvitationStatus = "PENDING" | "ACCEPTED" | "EXPIRED" | "REVOKED";

export type Invitation = {
  id: string;
  name: string;
  email: string;
  role: CompanyRole;
  status: InvitationStatus;
  createdAt: string;
  expiresAt?: string;
  departmentIds?: string[];
};

export type SubscriptionStatus = "TRIAL" | "ACTIVE" | "PAST_DUE" | "SUSPENDED" | "CANCELLED";

export type Subscription = {
  status: SubscriptionStatus;
  plan: string;
  maxActiveEmployees: number;
  trialEndsOn?: string;
  trialDaysLeft?: number;
  activeEmployees: number;
  nearEmployeeLimit: boolean;
};

export type AppNotification = {
  id: string;
  type: string;
  title: string;
  body: string;
  createdAt: string;
  readAt?: string;
};
