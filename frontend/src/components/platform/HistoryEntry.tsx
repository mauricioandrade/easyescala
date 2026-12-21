import type { SubscriptionChange } from "@/types/platform";
import { formatDateTime } from "@/utils/formatDate";
import { describeChanges } from "@/utils/subscriptionChanges";

export function HistoryEntry({ entry }: { entry: SubscriptionChange }) {
  return (
    <li className="grid gap-1 border-b py-3 last:border-b-0">
      <p className="text-xs text-muted-foreground">
        <time dateTime={entry.changedAt}>{formatDateTime(entry.changedAt)}</time>
        {" · "}{entry.changedByName ?? "Sistema"}
      </p>
      <ul className="text-sm">
        {describeChanges(entry.changes).map((line) => <li key={line}>{line}</li>)}
      </ul>
      {entry.note && <p className="text-sm text-muted-foreground">“{entry.note}”</p>}
    </li>
  );
}
