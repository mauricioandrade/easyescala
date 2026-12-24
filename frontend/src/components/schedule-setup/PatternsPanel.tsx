import { useState } from "react";
import { usePatternActions } from "@/hooks/usePatternActions";
import { usePatterns } from "@/hooks/usePatterns";
import { useShifts } from "@/hooks/useShifts";
import type { ArchiveStatus } from "@/types/structure";
import { ProblemAlert } from "../ProblemAlert";
import { QueryState } from "../QueryState";
import { CheckboxToggle } from "./CheckboxToggle";
import { PatternDialog } from "./PatternDialog";
import { PatternList } from "./PatternList";
import { EMPTY_PATTERNS } from "./scheduleSetupOptions";

export function PatternsPanel() {
  const [status, setStatus] = useState<ArchiveStatus>("ACTIVE");
  const patterns = usePatterns(status);
  const shifts = useShifts("ACTIVE");
  const actions = usePatternActions();
  const retry = () => void Promise.all([patterns.refetch(), shifts.refetch()]);
  return (
    <QueryState isPending={shifts.isPending} error={shifts.error} isEmpty={false} emptyMessage={null} onRetry={retry}>
      <div className="grid gap-4">
        <div className="flex flex-wrap items-center justify-between gap-2">
          <CheckboxToggle label="Mostrar arquivados" checked={status === "ARCHIVED"}
            onChange={(checked) => setStatus(checked ? "ARCHIVED" : "ACTIVE")} />
          <PatternDialog shifts={shifts.data ?? []} />
        </div>
        {actions.error && <ProblemAlert error={actions.error} />}
        <QueryState isPending={patterns.isPending} error={patterns.error} isEmpty={patterns.data?.length === 0}
          emptyMessage={EMPTY_PATTERNS[status]} onRetry={retry}>
          <PatternList patterns={patterns.data ?? []} shifts={shifts.data ?? []}
            onToggleArchive={actions.toggleArchive} />
        </QueryState>
      </div>
    </QueryState>
  );
}
