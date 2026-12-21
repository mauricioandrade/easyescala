import type { ReactNode } from "react";
import { ErrorBoundary } from "react-error-boundary";
import { useLocation } from "react-router";
import { ViewErrorFallback } from "./ViewErrorFallback";

type RouteErrorBoundaryProps = { children: ReactNode };

export function RouteErrorBoundary({ children }: RouteErrorBoundaryProps) {
  const { pathname } = useLocation();
  return (
    <ErrorBoundary FallbackComponent={ViewErrorFallback} resetKeys={[pathname]}>
      {children}
    </ErrorBoundary>
  );
}
