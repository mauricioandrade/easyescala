import { Navigate, Outlet } from "react-router";
import { useAuthenticatedSession } from "@/hooks/useSession";
import { homePathFor } from "@/utils/sessionRoutes";

export function RequireActiveCompany() {
  const session = useAuthenticatedSession();
  if (!session.activeCompanyId) return <Navigate to={homePathFor(session)} replace />;
  return <Outlet />;
}
