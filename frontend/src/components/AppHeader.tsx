import { Link } from "react-router";
import { useAuthenticatedSession } from "@/hooks/useSession";
import { activeMembership, ROUTES } from "@/utils/sessionRoutes";
import { AppNav } from "./AppNav";
import { LogoutButton } from "./LogoutButton";
import { NotificationBell } from "./NotificationBell";

export function AppHeader() {
  const session = useAuthenticatedSession();
  const companyName = activeMembership(session)?.companyName;
  return (
    <header className="border-b bg-background">
      <div className="mx-auto flex max-w-5xl flex-wrap items-center gap-x-6 gap-y-2 px-4 py-3 md:px-6">
        <Link to={ROUTES.home} className="font-semibold tracking-tight">EasyEscala</Link>
        <AppNav session={session} />
        <div className="ml-auto flex items-center gap-3 text-sm">
          {session.activeCompanyId && <NotificationBell />}
          <span className="text-muted-foreground">
            {session.user.name}
            {companyName && <span> · {companyName}</span>}
          </span>
          <LogoutButton />
        </div>
      </div>
    </header>
  );
}
