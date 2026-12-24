import type { ReactNode } from "react";
import type { Severity } from "@/types/scheduleGrid";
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
};

export function SeveritySection({ severity, groups, renderAction }: SeveritySectionProps) {
  return (
    <div className="grid gap-3">
      <h3 className="font-medium">{TITLES[severity]}</h3>
      {groups.map((group) => (
        <ViolationMessage key={group.id} group={group} severity={severity} action={renderAction?.(group)} />
      ))}
    </div>
  );
}
