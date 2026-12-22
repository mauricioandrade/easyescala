import { Navigate, Outlet } from "react-router";
import { useAuthenticatedSession } from "@/hooks/useSession";
import type { CompanyRole } from "@/types/session";
import { activeMembership, homePathFor } from "@/utils/sessionRoutes";

type RequireRoleProps = {
  roles: readonly CompanyRole[];
};

export function RequireRole({ roles }: RequireRoleProps) {
  const session = useAuthenticatedSession();
  const role = activeMembership(session)?.role;
  if (!role || !roles.includes(role)) return <Navigate to={homePathFor(session)} replace />;
  return <Outlet />;
}
