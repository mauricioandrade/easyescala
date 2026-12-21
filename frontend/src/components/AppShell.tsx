import { Outlet } from "react-router";
import { ErrorBoundary } from "react-error-boundary";
import { AppHeader } from "./AppHeader";
import { ViewErrorFallback } from "./ViewErrorFallback";

export function AppShell() {
  return (
    <div className="min-h-svh bg-muted/30">
      <AppHeader />
      <main className="mx-auto w-full max-w-5xl p-4 md:p-6">
        <ErrorBoundary FallbackComponent={ViewErrorFallback}>
          <Outlet />
        </ErrorBoundary>
      </main>
    </div>
  );
}
