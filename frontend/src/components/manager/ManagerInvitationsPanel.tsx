import { useState } from "react";
import { useInvitationActions } from "@/hooks/useInvitationActions";
import { useManagerInvitations } from "@/hooks/useManagers";
import { invitationColumns } from "../admin/invitationColumns";
import { revokeConfirmContent } from "../admin/statusConfirmContent";
import { ConfirmDialog } from "../ConfirmDialog";
import { DataTable } from "../DataTable";
import { Pagination } from "../Pagination";
import { ProblemAlert } from "../ProblemAlert";
import { QueryState } from "../QueryState";

export function ManagerInvitationsPanel() {
  const [page, setPage] = useState(0);
  const invitations = useManagerInvitations(page);
  const actions = useInvitationActions();
  return (
    <div className="grid gap-4">
      {actions.error && <ProblemAlert error={actions.error} />}
      <QueryState isPending={invitations.isPending} error={invitations.error}
        isEmpty={invitations.data?.content.length === 0} emptyMessage="Nenhum convite de gestor enviado ainda."
        onRetry={() => void invitations.refetch()}>
        <DataTable caption="Convites de gestores"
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
