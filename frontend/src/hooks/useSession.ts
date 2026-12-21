import { useQuery } from "@tanstack/react-query";
import { getSession } from "@/services/authService";
import type { Session } from "@/types/session";

export const SESSION_KEY = ["session"] as const;

type SessionState = {
  session: Session | null;
  isLoading: boolean;
  error: Error | null;
  refetch: () => void;
};

export function useSession(): SessionState {
  const query = useQuery({ queryKey: SESSION_KEY, queryFn: getSession });
  return {
    session: query.data ?? null,
    isLoading: query.isPending,
    error: query.error,
    refetch: () => void query.refetch(),
  };
}

export function useAuthenticatedSession(): Session {
  const { session } = useSession();
  if (!session) throw new Error("useAuthenticatedSession must be used inside RequireAuth");
  return session;
}
