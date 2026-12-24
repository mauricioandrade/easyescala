import { useKnownWarnings } from "@/hooks/useKnownWarnings";
import type { ScheduleGrid, Violation } from "@/types/scheduleGrid";
import type { ProblemPlace } from "@/utils/problemCell";
import { groupViolations } from "@/utils/violationMessages";
import { KnownWarningList } from "./KnownWarningList";
import { ViolationMessage } from "./ViolationMessage";

type KnownViolationsProps = {
  violations: Violation[];
  grid: ScheduleGrid;
  onGoTo?: (place: ProblemPlace) => void;
};

export function KnownViolations({ violations, grid, onGoTo }: KnownViolationsProps) {
  const warnings = useKnownWarnings(grid.department.id).data ?? [];
  if (violations.length === 0 && warnings.length === 0) return null;
  return (
    <details>
      <summary className="cursor-pointer text-sm font-medium">Avisos conhecidos ({violations.length})</summary>
      <div className="mt-3 grid gap-3">
        {groupViolations(violations, grid).map((group) => (
          <ViolationMessage key={group.id} group={group} severity="LEGAL_WARNING" onGoTo={onGoTo} />
        ))}
        {warnings.length > 0 && <KnownWarningList warnings={warnings} />}
      </div>
    </details>
  );
}
