import { Navigate } from "react-router";
import { useAuthenticatedSession } from "@/hooks/useSession";
import { homePathFor } from "@/utils/sessionRoutes";

export function HomeRedirect() {
  const session = useAuthenticatedSession();
  return <Navigate to={homePathFor(session)} replace />;
}
