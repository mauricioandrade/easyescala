import type { Session } from "@/types/session";

export const ROUTES = {
  login: "/entrar",
  forgotPassword: "/esqueci-senha",
  resetPassword: "/redefinir-senha",
  selectCompany: "/escolher-empresa",
  changePassword: "/senha",
  home: "/",
  platform: "/plataforma",
  adminMembers: "/admin/membros",
  invitation: "/convite",
  terms: "/termos",
  privacy: "/privacidade",
} as const;

export function homePathFor(session: Session): string {
  if (session.user.platformAdmin) return ROUTES.platform;
  if (session.activeCompanyId) return ROUTES.home;
  return ROUTES.selectCompany;
}

export function activeMembership(session: Session): Session["memberships"][number] | undefined {
  return session.memberships.find((membership) => membership.companyId === session.activeCompanyId);
}
