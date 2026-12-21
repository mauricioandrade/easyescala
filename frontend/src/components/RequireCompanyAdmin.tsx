import { Navigate, Outlet } from "react-router";
import { useAuthenticatedSession } from "@/hooks/useSession";
import { activeMembership, homePathFor } from "@/utils/sessionRoutes";

export function RequireCompanyAdmin() {
  const session = useAuthenticatedSession();
  if (activeMembership(session)?.role !== "COMPANY_ADMIN") return <Navigate to={homePathFor(session)} replace />;
  return <Outlet />;
}
