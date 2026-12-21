import { useState } from "react";
import { useInvitationActions } from "@/hooks/useInvitationActions";
import { useInvitations } from "@/hooks/useInvitations";
import { ConfirmDialog } from "../ConfirmDialog";
import { DataTable } from "../DataTable";
import { Pagination } from "../Pagination";
import { ProblemAlert } from "../ProblemAlert";
import { QueryState } from "../QueryState";
import { invitationColumns } from "./invitationColumns";
import { InviteDialog } from "./InviteDialog";
import { revokeConfirmContent } from "./statusConfirmContent";

export function InvitationsPanel() {
  const [page, setPage] = useState(0);
  const invitations = useInvitations(page);
  const actions = useInvitationActions();
  return (
    <div className="grid gap-4">
      <div><InviteDialog /></div>
      {actions.error && <ProblemAlert error={actions.error} />}
      <QueryState isPending={invitations.isPending} error={invitations.error}
        isEmpty={invitations.data?.content.length === 0} emptyMessage="Nenhum convite enviado ainda."
        onRetry={() => void invitations.refetch()}>
        <DataTable caption="Convites de administradores"
          columns={invitationColumns({ onResend: actions.resend, onRevoke: actions.revokeConfirm.ask })}
          rows={invitations.data?.content ?? []} getRowId={(invitation) => invitation.id} />
        <Pagination page={page} totalPages={invitations.data?.totalPages ?? 0} onPageChange={setPage} />
      </QueryState>
      <ConfirmDialog open={actions.revokeConfirm.target !== null}
        content={revokeConfirmContent(actions.revokeConfirm.target)} isPending={actions.isPending}
        onConfirm={actions.confirmRevoke} onClose={actions.revokeConfirm.close} />
    </div>
  );
}
