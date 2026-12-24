import type { ViolationGroup } from "@/utils/violationMessages";
import { ViolationMessage } from "./ViolationMessage";

type KnownViolationsProps = { count: number; groups: ViolationGroup[] };

export function KnownViolations({ count, groups }: KnownViolationsProps) {
  return (
    <details>
      <summary className="cursor-pointer text-sm font-medium">Avisos conhecidos ({count})</summary>
      <div className="mt-3 grid gap-3">
        {groups.map((group) => <ViolationMessage key={group.id} group={group} severity="LEGAL_WARNING" />)}
      </div>
    </details>
  );
}
