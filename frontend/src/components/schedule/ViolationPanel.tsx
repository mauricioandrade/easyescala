import { useId } from "react";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import type { ProblemPlace } from "@/utils/problemCell";
import { DISCLAIMER } from "@/utils/violationMessages";
import { bySeverity, countLabel } from "@/utils/scheduleCells";
import { FirstMonthNotice } from "./FirstMonthNotice";
import { KnownViolations } from "./KnownViolations";
import { KnownWarningDialog } from "./KnownWarningDialog";
import { ViolationSections } from "./ViolationSections";

type ViolationPanelProps = { grid: ScheduleGrid; onGoTo?: (place: ProblemPlace) => void };

export function ViolationPanel({ grid, onGoTo }: ViolationPanelProps) {
  const titleId = useId();
  const active = grid.violations.filter(({ known }) => !known);
  const known = grid.violations.filter((violation) => violation.known);
  const summary = bySeverity(active).map(({ severity, violations }) => countLabel(severity, violations.length))
    .join(", ");
  return (
    <section aria-labelledby={titleId} className="grid max-w-4xl gap-4 rounded-lg border bg-background p-4">
      <div className="grid gap-1">
        <h2 id={titleId} className="text-lg font-semibold">Problemas da escala</h2>
        <p aria-live="polite" className="text-sm">{summary || "Nenhum problema encontrado."}</p>
        {!grid.previousMonthScheduled && <FirstMonthNotice month={grid.month} />}
        <p className="text-sm text-muted-foreground">{DISCLAIMER}</p>
      </div>
      <ViolationSections violations={active} names={grid} onGoTo={onGoTo} renderLegalAction={(group) => (
        grid.status === "DRAFT" && <KnownWarningDialog group={group} employees={grid.rows} />
      )} />
      <KnownViolations violations={known} grid={grid} onGoTo={onGoTo} />
    </section>
  );
}
