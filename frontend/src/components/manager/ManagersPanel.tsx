import { useState } from "react";
import { useAdminStatusActions } from "@/hooks/useAdminStatusActions";
import { useManagers } from "@/hooks/useManagers";
import { statusConfirmContent } from "../admin/statusConfirmContent";
import { ConfirmDialog } from "../ConfirmDialog";
import { DataTable } from "../DataTable";
import { Pagination } from "../Pagination";
import { ProblemAlert } from "../ProblemAlert";
import { QueryState } from "../QueryState";
import { managerColumns } from "./managerColumns";

const EMPTY_MESSAGE = "Nenhum gestor ainda. Convide um gestor para cuidar de setores.";

export function ManagersPanel() {
  const [page, setPage] = useState(0);
  const managers = useManagers(page);
  const actions = useAdminStatusActions();
  return (
    <div className="grid gap-4">
      {actions.error && <ProblemAlert error={actions.error} />}
      <QueryState isPending={managers.isPending} error={managers.error} isEmpty={managers.data?.content.length === 0}
        emptyMessage={EMPTY_MESSAGE} onRetry={() => void managers.refetch()}>
        <DataTable caption="Gestores da empresa" columns={managerColumns(actions.confirm.ask)}
          rows={managers.data?.content ?? []} getRowId={(manager) => manager.id} />
        <Pagination page={page} totalPages={managers.data?.totalPages ?? 0} onPageChange={setPage} />
      </QueryState>
      <ConfirmDialog open={actions.confirm.target !== null} content={statusConfirmContent(actions.confirm.target)}
        isPending={actions.isPending} onConfirm={actions.confirmChange} onClose={actions.confirm.close} />
    </div>
  );
}
