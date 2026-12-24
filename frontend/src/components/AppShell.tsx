import { Outlet, useMatch } from "react-router";
import { cn } from "@/lib/utils";
import { useAuthenticatedSession } from "@/hooks/useSession";
import { activeMembership, ROUTES } from "@/utils/sessionRoutes";
import { AppHeader } from "./AppHeader";
import { RouteErrorBoundary } from "./RouteErrorBoundary";
import { TrialBanner } from "./TrialBanner";

export function AppShell() {
  const session = useAuthenticatedSession();
  const isCompanyAdmin = activeMembership(session)?.role === "COMPANY_ADMIN";
  const isWide = useMatch(ROUTES.schedule) !== null;
  return (
    <div className="min-h-svh bg-muted/30">
      <AppHeader />
      <TrialBanner isCompanyAdmin={isCompanyAdmin} />
      <main className={cn("mx-auto w-full p-4 md:p-6", !isWide && "max-w-5xl")}>
        <RouteErrorBoundary>
          <Outlet />
        </RouteErrorBoundary>
      </main>
    </div>
  );
}
