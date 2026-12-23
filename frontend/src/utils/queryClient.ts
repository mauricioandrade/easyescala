import { MutationCache, QueryCache, QueryClient } from "@tanstack/react-query";
import { toast } from "sonner";
import { SESSION_KEY } from "@/hooks/useSession";
import { ApiError } from "@/types/apiError";

const STALE_TIME_MS = 30_000;
export const SHARED_DATA_STALE_TIME_MS = 0;
const MAX_RETRIES = 2;
const FIRST_SERVER_ERROR = 500;
const UNAUTHORIZED = 401;
const SESSION_ENDED_TYPES = ["unauthenticated", "session-ended"];
const SESSION_ENDED_TOAST = "session-ended";
export const SESSION_ENDED_MESSAGE = "Sua sessão foi encerrada. Entre de novo.";

export function shouldRetry(failureCount: number, error: unknown): boolean {
  const isClientError = error instanceof ApiError && error.status < FIRST_SERVER_ERROR;
  return !isClientError && failureCount < MAX_RETRIES;
}

export function isSessionEnded(error: unknown): boolean {
  return error instanceof ApiError && error.status === UNAUTHORIZED && SESSION_ENDED_TYPES.includes(error.type);
}

function endSession(queryClient: QueryClient): void {
  queryClient.removeQueries({ predicate: (query) => query.queryKey[0] !== SESSION_KEY[0] });
  queryClient.setQueryData(SESSION_KEY, null);
  toast.info(SESSION_ENDED_MESSAGE, { id: SESSION_ENDED_TOAST });
}

export function createQueryClient(): QueryClient {
  const onError = (error: unknown) => {
    if (isSessionEnded(error)) endSession(queryClient);
  };
  const queryClient: QueryClient = new QueryClient({
    queryCache: new QueryCache({ onError }),
    mutationCache: new MutationCache({ onError }),
    defaultOptions: { queries: { staleTime: STALE_TIME_MS, retry: shouldRetry } },
  });
  return queryClient;
}
