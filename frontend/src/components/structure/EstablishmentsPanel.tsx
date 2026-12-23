import { useState } from "react";
import { useEstablishmentActions } from "@/hooks/useEstablishmentActions";
import { useEstablishments } from "@/hooks/useEstablishments";
import type { ArchiveStatus } from "@/types/structure";
import { ConfirmDialog } from "../ConfirmDialog";
import { Pagination } from "../Pagination";
import { ProblemAlert } from "../ProblemAlert";
import { QueryState } from "../QueryState";
import { archiveConfirmContent, EMPTY_MESSAGES } from "./structureMessages";
import { EstablishmentCard } from "./EstablishmentCard";

export function EstablishmentsPanel({ status }: { status: ArchiveStatus }) {
  const [page, setPage] = useState(0);
  const establishments = useEstablishments(status, page);
  const actions = useEstablishmentActions();
  const handlers = { onArchive: actions.archiveConfirm.ask, onReactivate: actions.reactivate };
  return (
    <div className="grid gap-4">
      {actions.error && <ProblemAlert error={actions.error} />}
      <QueryState isPending={establishments.isPending} error={establishments.error}
        isEmpty={establishments.data?.content.length === 0} emptyMessage={EMPTY_MESSAGES[status]}
        onRetry={() => void establishments.refetch()}>
        {establishments.data?.content.map((establishment) => (
          <EstablishmentCard key={establishment.id} establishment={establishment} handlers={handlers} />
        ))}
        <Pagination page={page} totalPages={establishments.data?.totalPages ?? 0} onPageChange={setPage} />
      </QueryState>
      <ConfirmDialog open={actions.archiveConfirm.target !== null}
        content={archiveConfirmContent(actions.archiveConfirm.target)} isPending={actions.isPending}
        onConfirm={actions.confirmArchive} onClose={actions.archiveConfirm.close} />
    </div>
  );
}
