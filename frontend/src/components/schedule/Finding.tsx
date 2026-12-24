import type { ProblemPlace } from "@/utils/problemCell";
import type { ViolationFinding } from "@/utils/violationMessages";

type FindingProps = { finding: ViolationFinding; onGoTo?: (place: ProblemPlace) => void };

export function Finding({ finding, onGoTo }: FindingProps) {
  if (!onGoTo) return finding.text;
  return (
    <button type="button" title="Ir para o dia na escala" onClick={() => onGoTo(finding.place)}
      className="cursor-pointer rounded-sm text-left underline decoration-dotted underline-offset-4 outline-none
        hover:decoration-solid focus-visible:ring-3 focus-visible:ring-ring/50">
      {finding.text}
    </button>
  );
}
