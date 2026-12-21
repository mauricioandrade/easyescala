import { useMutation, useQuery, type UseMutationResult, type UseQueryResult } from "@tanstack/react-query";
import { requestPasswordReset, resetPassword, validateResetToken } from "@/services/passwordResetService";

export function useRequestPasswordReset(): UseMutationResult<void, Error, string> {
  return useMutation({ mutationFn: requestPasswordReset });
}

export function useResetToken(token: string): UseQueryResult<boolean> {
  return useQuery({
    queryKey: ["password-reset", token],
    queryFn: async () => {
      await validateResetToken(token);
      return true;
    },
    retry: false,
    staleTime: Infinity,
  });
}

export function useResetPassword(token: string): UseMutationResult<void, Error, string> {
  return useMutation({ mutationFn: (newPassword: string) => resetPassword(token, newPassword) });
}
