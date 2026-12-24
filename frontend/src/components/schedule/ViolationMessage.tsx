import type { ReactNode } from "react";
import { cn } from "@/lib/utils";
import type { Severity } from "@/types/scheduleGrid";
import type { ViolationGroup } from "@/utils/violationMessages";

const EDGE_CLASSES: Record<Severity, string> = {
  BLOCKING: "border-red-700",
  LEGAL_WARNING: "border-red-600",
  ADVISORY: "border-amber-600",
};

type ViolationMessageProps = { group: ViolationGroup; severity: Severity; action?: ReactNode };

export function ViolationMessage({ group, severity, action }: ViolationMessageProps) {
  return (
    <article className={cn("grid gap-1 border-l-2 pl-3 text-sm", EDGE_CLASSES[severity])}>
      <h4 className="font-medium">{group.title}</h4>
      <p>{group.rule}</p>
      <ul className="list-disc pl-5">
        {group.findings.map(({ key, text }) => <li key={key}>{text}</li>)}
      </ul>
      {group.risk && <p className="text-muted-foreground">Risco: {group.risk}</p>}
      {action}
    </article>
  );
}
