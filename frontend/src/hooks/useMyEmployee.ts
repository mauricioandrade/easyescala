import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { getMyEmployee } from "@/services/meService";
import type { MyEmployee } from "@/types/me";
import { useAuthenticatedSession } from "./useSession";

export const MY_EMPLOYEE_KEY = ["me", "employee"] as const;

export function useMyEmployee(isEnabled = true): UseQueryResult<MyEmployee | null> {
  const session = useAuthenticatedSession();
  return useQuery({
    queryKey: [...MY_EMPLOYEE_KEY, session.activeCompanyId],
    queryFn: getMyEmployee,
    enabled: isEnabled && Boolean(session.activeCompanyId),
  });
}
