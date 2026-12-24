import type { CompanyRole, Session } from "@/types/session";

export const ROUTES = {
  login: "/entrar",
  forgotPassword: "/esqueci-senha",
  resetPassword: "/redefinir-senha",
  selectCompany: "/escolher-empresa",
  changePassword: "/senha",
  home: "/",
  platform: "/plataforma",
  platformNewCompany: "/plataforma/empresas/nova",
  platformCompany: "/plataforma/empresas/:companyId",
  adminMembers: "/admin/membros",
  structure: "/estrutura",
  employees: "/funcionarios",
  employeeNew: "/funcionarios/novo",
  employee: "/funcionarios/:employeeId",
  employeeEdit: "/funcionarios/:employeeId/editar",
  managers: "/gestores",
  schedule: "/escala",
  scheduleSetup: "/escala/configurar",
  myEmployee: "/meus-dados",
  invitation: "/convite",
  terms: "/termos",
  privacy: "/privacidade",
} as const;

const ROLE_HOME: Record<CompanyRole, string> = {
  COMPANY_ADMIN: ROUTES.employees,
  MANAGER: ROUTES.employees,
  EMPLOYEE: ROUTES.myEmployee,
};

export function homePathFor(session: Session): string {
  if (session.user.platformAdmin) return ROUTES.platform;
  const membership = activeMembership(session);
  if (membership) return ROLE_HOME[membership.role];
  return ROUTES.selectCompany;
}

export function activeMembership(session: Session): Session["memberships"][number] | undefined {
  return session.memberships.find((membership) => membership.companyId === session.activeCompanyId);
}

export function platformCompanyPath(id: string): string {
  return `/plataforma/empresas/${encodeURIComponent(id)}`;
}

export function employeePath(id: string): string {
  return `${ROUTES.employees}/${encodeURIComponent(id)}`;
}

export function employeeEditPath(id: string): string {
  return `${employeePath(id)}/editar`;
}
