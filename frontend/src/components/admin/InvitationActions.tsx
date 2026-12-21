import { Button } from "@/components/ui/button";
import type { Invitation } from "@/types/admin";

export type InvitationHandlers = {
  onResend: (invitation: Invitation) => void;
  onRevoke: (invitation: Invitation) => void;
};

type InvitationActionsProps = {
  invitation: Invitation;
  handlers: InvitationHandlers;
};

export function InvitationActions({ invitation, handlers }: InvitationActionsProps) {
  if (invitation.status !== "PENDING") return null;
  return (
    <div className="flex gap-2">
      <Button variant="outline" size="sm" aria-label={`Reenviar convite de ${invitation.name}`}
        onClick={() => handlers.onResend(invitation)}>
        Reenviar
      </Button>
      <Button variant="destructive" size="sm" aria-label={`Cancelar convite de ${invitation.name}`}
        onClick={() => handlers.onRevoke(invitation)}>
        Cancelar
      </Button>
    </div>
  );
}
