import { Button } from "@/components/ui/button";
import { useConfirmAction } from "@/hooks/useConfirmAction";
import { useEmployeeInvitation } from "@/hooks/useEmployeeInvitation";
import { ConfirmDialog } from "../ConfirmDialog";

const CONFIRM = {
  title: "Cancelar convite?",
  description: "O link enviado por e-mail deixa de funcionar. Você pode convidar de novo depois.",
  confirmLabel: "Cancelar convite",
};

export function InvitedActions({ employeeId }: { employeeId: string }) {
  const { invite, revoke } = useEmployeeInvitation(employeeId);
  const confirm = useConfirmAction<string>();
  const isPending = invite.isPending || revoke.isPending;
  return (
    <div className="flex flex-wrap gap-2">
      <Button size="sm" variant="outline" disabled={isPending} onClick={() => invite.mutate()}>Reenviar convite</Button>
      <Button size="sm" variant="outline" disabled={isPending} onClick={() => confirm.ask(employeeId)}>
        Cancelar convite
      </Button>
      <ConfirmDialog open={confirm.target !== null} content={CONFIRM} isPending={revoke.isPending}
        onConfirm={() => revoke.mutate(undefined, { onSettled: confirm.close })} onClose={confirm.close} />
    </div>
  );
}
