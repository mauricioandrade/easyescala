import type { ReactNode } from "react";
import { cn } from "@/lib/utils";
import type { Severity } from "@/types/scheduleGrid";
import type { ProblemPlace } from "@/utils/problemCell";
import type { ViolationGroup } from "@/utils/violationMessages";
import { Finding } from "./Finding";

const EDGE_CLASSES: Record<Severity, string> = {
  BLOCKING: "border-red-700",
  LEGAL_WARNING: "border-red-600",
  ADVISORY: "border-amber-600",
};

type ViolationMessageProps = {
  group: ViolationGroup;
  severity: Severity;
  action?: ReactNode;
  onGoTo?: (place: ProblemPlace) => void;
};

export function ViolationMessage({ group, severity, action, onGoTo }: ViolationMessageProps) {
  return (
    <article className={cn("grid gap-1 border-l-2 pl-3 text-sm", EDGE_CLASSES[severity])}>
      <h4 className="font-medium">{group.title}</h4>
      <p>{group.rule}</p>
      <ul className="list-disc pl-5">
        {group.findings.map((finding) => <li key={finding.key}><Finding finding={finding} onGoTo={onGoTo} /></li>)}
      </ul>
      {group.risk && <p className="text-muted-foreground">Risco: {group.risk}</p>}
      {action}
    </article>
  );
}
