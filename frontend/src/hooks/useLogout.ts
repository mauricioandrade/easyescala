import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useNavigate } from "react-router";
import { logout } from "@/services/authService";
import { ROUTES } from "@/utils/sessionRoutes";
import { SESSION_KEY } from "./useSession";

export function useLogout(): UseMutationResult<void, Error, void> {
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  return useMutation({
    mutationFn: logout,
    onSettled: () => {
      queryClient.clear();
      queryClient.setQueryData(SESSION_KEY, null);
      void navigate(ROUTES.login, { replace: true });
    },
  });
}
