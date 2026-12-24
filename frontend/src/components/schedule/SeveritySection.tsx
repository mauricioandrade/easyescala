import type { Severity } from "@/types/scheduleGrid";
import type { ViolationGroup } from "@/utils/violationMessages";
import { ViolationMessage } from "./ViolationMessage";

const TITLES: Record<Severity, string> = {
  BLOCKING: "Impossível",
  LEGAL_WARNING: "Avisos graves",
  ADVISORY: "Pontos de atenção",
};

type SeveritySectionProps = { severity: Severity; groups: ViolationGroup[] };

export function SeveritySection({ severity, groups }: SeveritySectionProps) {
  return (
    <div className="grid gap-3">
      <h3 className="font-medium">{TITLES[severity]}</h3>
      {groups.map((group) => <ViolationMessage key={group.id} group={group} severity={severity} />)}
    </div>
  );
}
