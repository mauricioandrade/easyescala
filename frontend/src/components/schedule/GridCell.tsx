import { memo } from "react";
import { cn } from "@/lib/utils";
import type { GridCell as Cell } from "@/types/scheduleGrid";
import { cellCode, cellDescription, cellLabel, type CellMark } from "@/utils/scheduleCells";
import { CELL_FOCUS_CLASS, cellTone, MARK_CLASSES, type TonedShift } from "@/utils/scheduleTones";

type GridCellProps = {
  cell: Cell;
  shift?: TonedShift;
  mark?: CellMark;
  row: number;
  col: number;
  isTabStop?: boolean;
  isSelected?: boolean;
};

/** Memoized because the grid has about a thousand cells and only a few change with each arrow key. */
export const GridCell = memo(function GridCell(
  { cell, shift, mark, row, col, isTabStop, isSelected }: GridCellProps,
) {
  return (
    <td role="gridcell" aria-label={cellLabel(cell, shift, mark)} title={cellDescription(cell, shift)}
      data-row={row} data-col={col} tabIndex={isTabStop ? 0 : -1} aria-selected={isSelected}
      className={cn("border-b p-0.5 text-center", CELL_FOCUS_CLASS,
        isTabStop !== undefined && "cursor-pointer select-none",
        isSelected && "bg-foreground")}>
      <span aria-hidden="true"
        className={cn("relative flex h-8 items-center justify-center rounded-sm px-1 font-medium",
          isSelected && "bg-background", cellTone(cell, shift))}>
        {cellCode(cell, shift)}
        {mark && <span className={cn("absolute top-0 right-0", MARK_CLASSES[mark.severity])} />}
      </span>
    </td>
  );
});
