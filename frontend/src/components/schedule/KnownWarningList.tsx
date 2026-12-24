import { Button } from "@/components/ui/button";
import { useRevokeKnownWarning } from "@/hooks/useKnownWarnings";
import type { KnownWarning } from "@/types/scheduleGrid";
import { formatDate } from "@/utils/formatDate";
import { ruleTitle } from "@/utils/violationMessages";

export function KnownWarningList({ warnings }: { warnings: KnownWarning[] }) {
  const { isPending, revoke } = useRevokeKnownWarning();
  return (
    <ul aria-label="Avisos marcados como conhecidos" className="grid gap-3 border-t pt-3 text-sm">
      {warnings.map(({ id, ruleCode, employees, reason, createdAt }) => (
        <li key={id} className="flex flex-wrap items-start justify-between gap-2">
          <div className="min-w-0">
            <p className="font-medium">{ruleTitle(ruleCode)}</p>
            <p>{employees.map(({ name }) => name).join(", ")}</p>
            <p className="break-words text-muted-foreground">Motivo em {formatDate(createdAt)}: {reason}</p>
          </div>
          <Button type="button" variant="outline" size="sm" disabled={isPending}
            aria-label={`Desfazer: ${ruleTitle(ruleCode)}`} onClick={() => revoke(id)}>
            Desfazer
          </Button>
        </li>
      ))}
    </ul>
  );
}
