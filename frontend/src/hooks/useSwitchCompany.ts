import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { useNavigate } from "react-router";
import { switchCompany } from "@/services/authService";
import type { Session } from "@/types/session";
import { ROUTES } from "@/utils/sessionRoutes";
import { SESSION_KEY } from "./useSession";

export function useSwitchCompany(): UseMutationResult<Session, Error, string> {
  const queryClient = useQueryClient();
  const navigate = useNavigate();
  return useMutation({
    mutationFn: switchCompany,
    onSuccess: (session) => {
      queryClient.clear();
      queryClient.setQueryData(SESSION_KEY, session);
      void navigate(ROUTES.home, { replace: true });
    },
  });
}
