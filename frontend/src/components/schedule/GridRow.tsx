import type { GridSelection } from "@/hooks/useGridSelection";
import type { GridRow as Row } from "@/types/scheduleGrid";
import { isInside } from "@/utils/gridSelection";
import { cellKey, type CellMark } from "@/utils/scheduleCells";
import type { TonedShift } from "@/utils/scheduleTones";
import { GridCell } from "./GridCell";
import { RowHeader } from "./RowHeader";
import { TotalsCells } from "./TotalsCells";

type GridRowProps = {
  row: Row;
  index: number;
  shifts: Map<string, TonedShift>;
  marks: Map<string, CellMark>;
  selection?: GridSelection;
};

export function GridRow({ row, index, shifts, marks, selection }: GridRowProps) {
  return (
    <tr>
      <RowHeader row={row} />
      {row.cells.map((cell, col) => (
        <GridCell key={cell.date} cell={cell} shift={shifts.get(cell.shiftId ?? "")} row={index} col={col}
          mark={marks.get(cellKey(row.employeeId, cell.date))}
          isTabStop={selection && selection.focus.row === index && selection.focus.col === col}
          isSelected={selection && isInside(selection.area, { row: index, col })} />
      ))}
      <TotalsCells totals={row.totals} holidayBalance={row.holidayBalance} />
    </tr>
  );
}
