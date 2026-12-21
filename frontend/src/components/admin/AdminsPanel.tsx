import { useState } from "react";
import { useAdminStatusActions } from "@/hooks/useAdminStatusActions";
import { useMembers } from "@/hooks/useMembers";
import { ConfirmDialog } from "../ConfirmDialog";
import { DataTable } from "../DataTable";
import { Pagination } from "../Pagination";
import { ProblemAlert } from "../ProblemAlert";
import { QueryState } from "../QueryState";
import { adminColumns } from "./adminColumns";
import { statusConfirmContent } from "./statusConfirmContent";

export function AdminsPanel() {
  const [page, setPage] = useState(0);
  const members = useMembers(page);
  const actions = useAdminStatusActions();
  return (
    <div className="grid gap-4">
      {actions.error && <ProblemAlert error={actions.error} />}
      <QueryState isPending={members.isPending} error={members.error} isEmpty={members.data?.content.length === 0}
        emptyMessage="Nenhum administrador encontrado." onRetry={() => void members.refetch()}>
        <DataTable caption="Administradores da empresa" columns={adminColumns(actions.confirm.ask)}
          rows={members.data?.content ?? []} getRowId={(member) => member.id} />
        <Pagination page={page} totalPages={members.data?.totalPages ?? 0} onPageChange={setPage} />
      </QueryState>
      <ConfirmDialog open={actions.confirm.target !== null} content={statusConfirmContent(actions.confirm.target)}
        isPending={actions.isPending} onConfirm={actions.confirmChange} onClose={actions.confirm.close} />
    </div>
  );
}
