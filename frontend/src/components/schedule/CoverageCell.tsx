import { cn } from "@/lib/utils";
import type { GridCoverage } from "@/types/scheduleGrid";
import { coverageLabel, isBelowMinimum } from "@/utils/coverageCells";
import { CELL_FOCUS_CLASS } from "@/utils/scheduleTones";

type CoverageCellProps = { date: string; shiftId: string; col: number; coverage?: GridCoverage };

export function CoverageCell({ date, shiftId, col, coverage }: CoverageCellProps) {
  const isShort = coverage !== undefined && isBelowMinimum(coverage);
  const label = coverageLabel(date, coverage);
  return (
    <td role="gridcell" aria-label={label} title={label} data-coverage={shiftId} data-col={col} tabIndex={-1}
      className={cn("bg-muted/50 px-1 text-center text-xs", CELL_FOCUS_CLASS,
        isShort && "font-semibold text-red-700 underline")}>
      {coverage?.scheduled ?? 0}
      {coverage && coverage.required > 0 && <span>/{coverage.required}</span>}
      {coverage && coverage.breakGaps.length > 0 && <span aria-hidden="true">*</span>}
    </td>
  );
}
