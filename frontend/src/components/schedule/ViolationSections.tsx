import type { Violation } from "@/types/scheduleGrid";
import { bySeverity } from "@/utils/scheduleCells";
import { groupViolations, type ViolationNames } from "@/utils/violationMessages";
import { SeveritySection } from "./SeveritySection";

type ViolationSectionsProps = { violations: Violation[]; names: ViolationNames };

export function ViolationSections({ violations, names }: ViolationSectionsProps) {
  return (
    <>
      {bySeverity(violations).map((section) => (
        <SeveritySection key={section.severity} severity={section.severity}
          groups={groupViolations(section.violations, names)} />
      ))}
    </>
  );
}
