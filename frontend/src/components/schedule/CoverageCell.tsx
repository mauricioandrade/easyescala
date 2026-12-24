import { cn } from "@/lib/utils";
import type { GridCoverage } from "@/types/scheduleGrid";
import { coverageLabel, isBelowMinimum } from "@/utils/coverageCells";

type CoverageCellProps = { date: string; coverage?: GridCoverage };

export function CoverageCell({ date, coverage }: CoverageCellProps) {
  const isShort = coverage !== undefined && isBelowMinimum(coverage);
  const label = coverageLabel(date, coverage);
  return (
    <td role="gridcell" aria-label={label} title={label}
      className={cn("bg-muted/50 px-1 text-center text-xs", isShort && "font-semibold text-red-700 underline")}>
      {coverage?.scheduled ?? 0}
      {coverage && coverage.required > 0 && <span>/{coverage.required}</span>}
      {coverage && coverage.breakGaps.length > 0 && <span aria-hidden="true">*</span>}
    </td>
  );
}
