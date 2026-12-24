import type { CompanyRole, Session } from "@/types/session";
import { activeMembership, ROUTES } from "./sessionRoutes";

export type NavItem = { to: string; label: string };

const MY_EMPLOYEE_ITEM: NavItem = { to: ROUTES.myEmployee, label: "Meus dados" };

const ROLE_ITEMS: Record<CompanyRole, NavItem[]> = {
  COMPANY_ADMIN: [
    { to: ROUTES.structure, label: "Estrutura" },
    { to: ROUTES.employees, label: "Funcionários" },
    { to: ROUTES.schedule, label: "Escala" },
    { to: ROUTES.scheduleSetup, label: "Configurar escala" },
    { to: ROUTES.managers, label: "Gestores" },
    { to: ROUTES.adminMembers, label: "Administradores" },
  ],
  MANAGER: [{ to: ROUTES.employees, label: "Funcionários" }, { to: ROUTES.schedule, label: "Escala" }],
  EMPLOYEE: [MY_EMPLOYEE_ITEM],
};

export function navItemsFor(session: Session, hasEmployeeRecord = false): NavItem[] {
  const items: NavItem[] = [];
  if (session.user.platformAdmin) items.push({ to: ROUTES.platform, label: "Empresas" });
  const role = activeMembership(session)?.role;
  if (role) items.push(...ROLE_ITEMS[role]);
  if (hasEmployeeRecord && role !== "EMPLOYEE") items.push(MY_EMPLOYEE_ITEM);
  if (session.memberships.length > 1) items.push({ to: ROUTES.selectCompany, label: "Trocar empresa" });
  items.push({ to: ROUTES.changePassword, label: "Trocar senha" });
  return items;
}
