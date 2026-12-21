import { Navigate, Outlet } from "react-router";
import { useAuthenticatedSession } from "@/hooks/useSession";
import { homePathFor } from "@/utils/sessionRoutes";

export function RequirePlatformAdmin() {
  const session = useAuthenticatedSession();
  if (!session.user.platformAdmin) return <Navigate to={homePathFor(session)} replace />;
  return <Outlet />;
}
