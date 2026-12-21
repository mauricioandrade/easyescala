import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { login, type LoginRequest } from "@/services/authService";
import type { Session } from "@/types/session";
import { SESSION_KEY } from "./useSession";

export function useLogin(): UseMutationResult<Session, Error, LoginRequest> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: login,
    onSuccess: (session) => {
      queryClient.clear();
      queryClient.setQueryData(SESSION_KEY, session);
    },
  });
}
