import type { ReactNode } from "react";
import type { Violation } from "@/types/scheduleGrid";
import { bySeverity } from "@/utils/scheduleCells";
import { groupViolations, type ViolationGroup, type ViolationNames } from "@/utils/violationMessages";
import { SeveritySection } from "./SeveritySection";

type ViolationSectionsProps = {
  violations: Violation[];
  names: ViolationNames;
  renderLegalAction?: (group: ViolationGroup) => ReactNode;
};

export function ViolationSections({ violations, names, renderLegalAction }: ViolationSectionsProps) {
  return (
    <>
      {bySeverity(violations).map((section) => (
        <SeveritySection key={section.severity} severity={section.severity}
          groups={groupViolations(section.violations, names)}
          renderAction={section.severity === "LEGAL_WARNING" ? renderLegalAction : undefined} />
      ))}
    </>
  );
}
