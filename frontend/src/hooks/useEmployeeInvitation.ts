import { useMutation, useQueryClient, type UseMutationResult } from "@tanstack/react-query";
import { toast } from "sonner";
import { inviteEmployee, revokeEmployeeInvitation } from "@/services/employeeCommandService";
import { errorMessage } from "@/utils/apiErrors";
import { EMPLOYEES_KEY } from "./useEmployees";

type InvitationActions = {
  invite: UseMutationResult<unknown, Error, void>;
  revoke: UseMutationResult<void, Error, void>;
};

function useInvitationMutation<T>(send: () => Promise<T>, success: string): UseMutationResult<T, Error, void> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: send,
    onSuccess: () => {
      toast.success(success);
      void queryClient.invalidateQueries({ queryKey: EMPLOYEES_KEY });
    },
    onError: (error) => toast.error(errorMessage(error)),
  });
}

export function useEmployeeInvitation(employeeId: string): InvitationActions {
  return {
    invite: useInvitationMutation(() => inviteEmployee(employeeId), "Convite enviado por e-mail."),
    revoke: useInvitationMutation(() => revokeEmployeeInvitation(employeeId), "Convite cancelado."),
  };
}
