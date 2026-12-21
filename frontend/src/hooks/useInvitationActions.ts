import { toast } from "sonner";
import type { Invitation } from "@/types/admin";
import { useConfirmAction, type ConfirmAction } from "./useConfirmAction";
import { useResendInvitation, useRevokeInvitation } from "./useInvitations";

type InvitationActions = {
  revokeConfirm: ConfirmAction<Invitation>;
  resend: (invitation: Invitation) => void;
  confirmRevoke: () => void;
  isPending: boolean;
  error: Error | null;
};

export function useInvitationActions(): InvitationActions {
  const revokeConfirm = useConfirmAction<Invitation>();
  const resendMutation = useResendInvitation();
  const revokeMutation = useRevokeInvitation();
  const resend = (invitation: Invitation) => {
    revokeMutation.reset();
    resendMutation.mutate(invitation.id, {
      onSuccess: () => toast.success(`Convite reenviado para ${invitation.email}.`),
    });
  };
  const confirmRevoke = () => {
    const target = revokeConfirm.target;
    if (!target) return;
    resendMutation.reset();
    revokeMutation.mutate(target.id, {
      onSuccess: () => toast.success("Convite cancelado."),
      onSettled: revokeConfirm.close,
    });
  };
  return {
    revokeConfirm,
    resend,
    confirmRevoke,
    isPending: resendMutation.isPending || revokeMutation.isPending,
    error: resendMutation.error ?? revokeMutation.error,
  };
}
