import type { AppNotification, Invitation, Member, Subscription } from "@/types/admin";
import type { Page } from "@/types/page";

export function page<T>(content: T[], overrides: Partial<Page<T>> = {}): Page<T> {
  const totalPages = content.length > 0 ? 1 : 0;
  return { content, page: 0, size: 20, totalElements: content.length, totalPages, ...overrides };
}

export function member(overrides: Partial<Member> = {}): Member {
  return {
    id: "m-1",
    userId: "u-1",
    name: "Maria Souza",
    email: "maria@posto.com",
    role: "COMPANY_ADMIN",
    status: "ACTIVE",
    ...overrides,
  };
}

export function invitation(overrides: Partial<Invitation> = {}): Invitation {
  return {
    id: "i-1",
    name: "Ana Lima",
    email: "ana@posto.com",
    role: "COMPANY_ADMIN",
    status: "PENDING",
    createdAt: "2026-12-20T10:00:00Z",
    expiresAt: "2026-12-23T10:00:00Z",
    ...overrides,
  };
}

export function subscription(overrides: Partial<Subscription> = {}): Subscription {
  return {
    status: "TRIAL",
    plan: "Básico",
    maxActiveEmployees: 25,
    trialEndsOn: "2027-01-02",
    trialDaysLeft: 12,
    activeEmployees: 3,
    nearEmployeeLimit: false,
    ...overrides,
  };
}

export function notification(overrides: Partial<AppNotification> = {}): AppNotification {
  return {
    id: "n-1",
    type: "TRIAL_ENDING",
    title: "Seu teste termina em 7 dias",
    body: "Fale com o suporte para continuar usando o EasyEscala.",
    createdAt: "2026-12-21T09:00:00Z",
    ...overrides,
  };
}
