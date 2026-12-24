import { activeMembership } from "@/utils/sessionRoutes";
import { useSession } from "./useSession";

export function useIsCompanyAdmin(): boolean {
  const { session } = useSession();
  return session !== null && activeMembership(session)?.role === "COMPANY_ADMIN";
}
