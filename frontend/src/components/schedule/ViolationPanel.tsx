import { useId } from "react";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { groupViolations, DISCLAIMER } from "@/utils/violationMessages";
import { bySeverity, countLabel } from "@/utils/scheduleCells";
import { KnownViolations } from "./KnownViolations";
import { ViolationSections } from "./ViolationSections";

export function ViolationPanel({ grid }: { grid: ScheduleGrid }) {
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
        <p className="text-sm text-muted-foreground">{DISCLAIMER}</p>
      </div>
      <ViolationSections violations={active} names={grid} />
      {known.length > 0 && <KnownViolations count={known.length} groups={groupViolations(known, grid)} />}
    </section>
  );
}
