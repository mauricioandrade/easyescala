import { useMutation, type UseMutationResult } from "@tanstack/react-query";
import { changePassword, type ChangePasswordRequest } from "@/services/authService";

export function useChangePassword(): UseMutationResult<void, Error, ChangePasswordRequest> {
  return useMutation({ mutationFn: changePassword });
}
