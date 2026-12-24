import { useId } from "react";
import type { ScheduleGrid, Severity } from "@/types/scheduleGrid";
import { groupViolations, DISCLAIMER } from "@/utils/violationMessages";
import { countLabel } from "@/utils/scheduleCells";
import { KnownViolations } from "./KnownViolations";
import { SeveritySection } from "./SeveritySection";

const SEVERITIES: Severity[] = ["BLOCKING", "LEGAL_WARNING", "ADVISORY"];

export function ViolationPanel({ grid }: { grid: ScheduleGrid }) {
  const titleId = useId();
  const active = grid.violations.filter(({ known }) => !known);
  const known = grid.violations.filter((violation) => violation.known);
  const sections = SEVERITIES.map((severity) => ({
    severity, violations: active.filter((violation) => violation.severity === severity),
  })).filter(({ violations }) => violations.length > 0);
  const summary = sections.map(({ severity, violations }) => countLabel(severity, violations.length)).join(", ");
  return (
    <section aria-labelledby={titleId} className="grid max-w-4xl gap-4 rounded-lg border bg-background p-4">
      <div className="grid gap-1">
        <h2 id={titleId} className="text-lg font-semibold">Problemas da escala</h2>
        <p aria-live="polite" className="text-sm">{summary || "Nenhum problema encontrado."}</p>
        <p className="text-sm text-muted-foreground">{DISCLAIMER}</p>
      </div>
      {sections.map(({ severity, violations }) => (
        <SeveritySection key={severity} severity={severity} groups={groupViolations(violations, grid)} />
      ))}
      {known.length > 0 && <KnownViolations count={known.length} groups={groupViolations(known, grid)} />}
    </section>
  );
}
