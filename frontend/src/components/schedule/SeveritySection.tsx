import type { ReactNode } from "react";
import type { Severity } from "@/types/scheduleGrid";
import type { ProblemPlace } from "@/utils/problemCell";
import type { ViolationGroup } from "@/utils/violationMessages";
import { ViolationMessage } from "./ViolationMessage";

const TITLES: Record<Severity, string> = {
  BLOCKING: "Impossível",
  LEGAL_WARNING: "Avisos graves",
  ADVISORY: "Pontos de atenção",
};

type SeveritySectionProps = {
  severity: Severity;
  groups: ViolationGroup[];
  renderAction?: (group: ViolationGroup) => ReactNode;
  onGoTo?: (place: ProblemPlace) => void;
};

export function SeveritySection({ severity, groups, renderAction, onGoTo }: SeveritySectionProps) {
  return (
    <div className="grid gap-3">
      <h3 className="font-medium">{TITLES[severity]}</h3>
      {groups.map((group) => (
        <ViolationMessage key={group.id} group={group} severity={severity} action={renderAction?.(group)}
          onGoTo={onGoTo} />
      ))}
    </div>
  );
}
