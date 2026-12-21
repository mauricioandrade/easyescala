import { useState } from "react";
import { useSubscriptionHistory } from "@/hooks/usePlatformCompany";
import { Pagination } from "../Pagination";
import { QueryState } from "../QueryState";
import { HistoryEntry } from "./HistoryEntry";

export function SubscriptionHistory({ companyId }: { companyId: string }) {
  const [page, setPage] = useState(0);
  const history = useSubscriptionHistory(companyId, page);
  return (
    <section aria-labelledby="history-title" className="grid gap-2 rounded-xl border p-4">
      <h2 id="history-title" className="text-lg font-semibold">Histórico da assinatura</h2>
      <QueryState isPending={history.isPending} error={history.error} isEmpty={history.data?.content.length === 0}
        emptyMessage="Nenhuma alteração registrada." onRetry={() => void history.refetch()}>
        <ol>
          {history.data?.content.map((entry) => <HistoryEntry key={entry.changedAt} entry={entry} />)}
        </ol>
        <Pagination page={page} totalPages={history.data?.totalPages ?? 0} onPageChange={setPage} />
      </QueryState>
    </section>
  );
}
