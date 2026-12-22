import type { Session } from "@/types/session";
import { navItemsFor, type NavItem } from "@/utils/navItems";
import { MANAGEMENT_ROLES } from "@/utils/roles";
import { activeMembership } from "@/utils/sessionRoutes";
import { useMyEmployee } from "./useMyEmployee";

export function useNavItems(session: Session): NavItem[] {
  const role = activeMembership(session)?.role;
  const isManagement = role !== undefined && MANAGEMENT_ROLES.includes(role);
  const myEmployee = useMyEmployee(isManagement);
  return navItemsFor(session, isManagement && Boolean(myEmployee.data));
}
