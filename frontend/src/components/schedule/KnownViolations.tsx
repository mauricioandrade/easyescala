import { useKnownWarnings } from "@/hooks/useKnownWarnings";
import type { ScheduleGrid, Violation } from "@/types/scheduleGrid";
import { groupViolations } from "@/utils/violationMessages";
import { KnownWarningList } from "./KnownWarningList";
import { ViolationMessage } from "./ViolationMessage";

export function KnownViolations({ violations, grid }: { violations: Violation[]; grid: ScheduleGrid }) {
  const warnings = useKnownWarnings(grid.department.id).data ?? [];
  if (violations.length === 0 && warnings.length === 0) return null;
  return (
    <details>
      <summary className="cursor-pointer text-sm font-medium">Avisos conhecidos ({violations.length})</summary>
      <div className="mt-3 grid gap-3">
        {groupViolations(violations, grid).map((group) => (
          <ViolationMessage key={group.id} group={group} severity="LEGAL_WARNING" />
        ))}
        {warnings.length > 0 && <KnownWarningList warnings={warnings} />}
      </div>
    </details>
  );
}
