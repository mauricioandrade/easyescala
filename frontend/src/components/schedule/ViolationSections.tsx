import type { ReactNode } from "react";
import type { Violation } from "@/types/scheduleGrid";
import type { ProblemPlace } from "@/utils/problemCell";
import { bySeverity } from "@/utils/scheduleCells";
import { groupViolations, type ViolationGroup, type ViolationNames } from "@/utils/violationMessages";
import { SeveritySection } from "./SeveritySection";

type ViolationSectionsProps = {
  violations: Violation[];
  names: ViolationNames;
  renderLegalAction?: (group: ViolationGroup) => ReactNode;
  onGoTo?: (place: ProblemPlace) => void;
};

export function ViolationSections({ violations, names, renderLegalAction, onGoTo }: ViolationSectionsProps) {
  return (
    <>
      {bySeverity(violations).map((section) => (
        <SeveritySection key={section.severity} severity={section.severity}
          groups={groupViolations(section.violations, names)} onGoTo={onGoTo}
          renderAction={section.severity === "LEGAL_WARNING" ? renderLegalAction : undefined} />
      ))}
    </>
  );
}
