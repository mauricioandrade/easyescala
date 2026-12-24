import { cn } from "@/lib/utils";
import type { GridCell as Cell } from "@/types/scheduleGrid";
import { cellCode, cellDescription, cellLabel, type CellMark } from "@/utils/scheduleCells";
import { cellTone, MARK_CLASSES, type TonedShift } from "@/utils/scheduleTones";

type GridCellProps = { cell: Cell; shift?: TonedShift; mark?: CellMark };

export function GridCell({ cell, shift, mark }: GridCellProps) {
  return (
    <td role="gridcell" aria-label={cellLabel(cell, shift, mark)} title={cellDescription(cell, shift)}
      className="border-b p-0.5 text-center">
      <span aria-hidden="true"
        className={cn("relative flex h-8 items-center justify-center rounded-sm px-1 font-medium",
          cellTone(cell, shift))}>
        {cellCode(cell, shift)}
        {mark && <span className={cn("absolute top-0 right-0", MARK_CLASSES[mark.severity])} />}
      </span>
    </td>
  );
}
