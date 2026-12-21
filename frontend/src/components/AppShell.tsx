import { Outlet } from "react-router";
import { useAuthenticatedSession } from "@/hooks/useSession";
import { activeMembership } from "@/utils/sessionRoutes";
import { AppHeader } from "./AppHeader";
import { RouteErrorBoundary } from "./RouteErrorBoundary";
import { TrialBanner } from "./TrialBanner";

export function AppShell() {
  const session = useAuthenticatedSession();
  const isCompanyAdmin = activeMembership(session)?.role === "COMPANY_ADMIN";
  return (
    <div className="min-h-svh bg-muted/30">
      <AppHeader />
      <TrialBanner isCompanyAdmin={isCompanyAdmin} />
      <main className="mx-auto w-full max-w-5xl p-4 md:p-6">
        <RouteErrorBoundary>
          <Outlet />
        </RouteErrorBoundary>
      </main>
    </div>
  );
}
