import type { CompanyRole, Session } from "@/types/session";
import { activeMembership, ROUTES } from "./sessionRoutes";

export type NavItem = { to: string; label: string };

const ROLE_ITEMS: Record<CompanyRole, NavItem[]> = {
  COMPANY_ADMIN: [
    { to: ROUTES.structure, label: "Estrutura" },
    { to: ROUTES.employees, label: "Funcionários" },
    { to: ROUTES.managers, label: "Gestores" },
    { to: ROUTES.adminMembers, label: "Administradores" },
  ],
  MANAGER: [{ to: ROUTES.employees, label: "Funcionários" }],
  EMPLOYEE: [{ to: ROUTES.myEmployee, label: "Meus dados" }],
};

export function navItemsFor(session: Session): NavItem[] {
  const items: NavItem[] = [];
  if (session.user.platformAdmin) items.push({ to: ROUTES.platform, label: "Empresas" });
  const role = activeMembership(session)?.role;
  if (role) items.push(...ROLE_ITEMS[role]);
  if (session.memberships.length > 1) items.push({ to: ROUTES.selectCompany, label: "Trocar empresa" });
  items.push({ to: ROUTES.changePassword, label: "Trocar senha" });
  return items;
}
