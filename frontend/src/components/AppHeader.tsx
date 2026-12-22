import { Link } from "react-router";
import { useAuthenticatedSession } from "@/hooks/useSession";
import { MANAGEMENT_ROLES } from "@/utils/roles";
import { activeMembership, ROUTES } from "@/utils/sessionRoutes";
import { AppNav } from "./AppNav";
import { EmployeeLimitIndicator } from "./EmployeeLimitIndicator";
import { LogoutButton } from "./LogoutButton";
import { NotificationBell } from "./NotificationBell";

export function AppHeader() {
  const session = useAuthenticatedSession();
  const membership = activeMembership(session);
  const isManagement = membership !== undefined && MANAGEMENT_ROLES.includes(membership.role);
  return (
    <header className="border-b bg-background">
      <div className="mx-auto flex max-w-5xl flex-wrap items-center gap-x-6 gap-y-2 px-4 py-3 md:px-6">
        <Link to={ROUTES.home} className="font-semibold tracking-tight">EasyEscala</Link>
        <AppNav session={session} />
        <div className="ml-auto flex items-center gap-3 text-sm">
          <EmployeeLimitIndicator isEnabled={isManagement} />
          {session.activeCompanyId && <NotificationBell />}
          <span className="text-muted-foreground">
            {session.user.name}
            {membership && <span> · {membership.companyName}</span>}
          </span>
          <LogoutButton />
        </div>
      </div>
    </header>
  );
}
