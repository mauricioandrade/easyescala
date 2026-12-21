import type { Session } from "@/types/session";
import { activeMembership, ROUTES } from "./sessionRoutes";

export type NavItem = { to: string; label: string };

export function navItemsFor(session: Session): NavItem[] {
  const items: NavItem[] = [];
  if (session.user.platformAdmin) items.push({ to: ROUTES.platform, label: "Empresas" });
  if (session.activeCompanyId) items.push({ to: ROUTES.home, label: "Início" });
  if (activeMembership(session)?.role === "COMPANY_ADMIN") {
    items.push({ to: ROUTES.adminMembers, label: "Administradores" });
  }
  if (session.memberships.length > 1) items.push({ to: ROUTES.selectCompany, label: "Trocar empresa" });
  items.push({ to: ROUTES.changePassword, label: "Trocar senha" });
  return items;
}
