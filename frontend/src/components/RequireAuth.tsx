import { Navigate, Outlet, useLocation } from "react-router";
import { PageLoading } from "@/components/PageLoading";
import { useSession } from "@/hooks/useSession";
import { ROUTES } from "@/utils/sessionRoutes";
import { ProblemAlert } from "./ProblemAlert";

export function RequireAuth() {
  const { session, isLoading, error, refetch } = useSession();
  const location = useLocation();
  if (isLoading) return <PageLoading />;
  if (error) {
    return (
      <main className="mx-auto max-w-md p-6">
        <ProblemAlert error={error} title="Não foi possível carregar sua sessão" onRetry={refetch} />
      </main>
    );
  }
  if (!session) return <Navigate to={ROUTES.login} replace state={{ from: location.pathname }} />;
  return <Outlet />;
}
