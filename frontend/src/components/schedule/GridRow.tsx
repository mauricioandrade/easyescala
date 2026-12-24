import type { GridRow as Row } from "@/types/scheduleGrid";
import { cellKey, type CellMark } from "@/utils/scheduleCells";
import type { TonedShift } from "@/utils/scheduleTones";
import { GridCell } from "./GridCell";
import { TotalsCells } from "./TotalsCells";

type GridRowProps = { row: Row; shifts: Map<string, TonedShift>; marks: Map<string, CellMark> };

export function GridRow({ row, shifts, marks }: GridRowProps) {
  return (
    <tr>
      <th scope="row" className="sticky left-0 z-10 max-w-32 border-r border-b bg-background px-2
        sm:max-w-52 sm:px-3 py-1 text-left font-medium">
        <span className="block truncate" title={row.name}>{row.name}</span>
        <span className="block truncate text-xs font-normal text-muted-foreground">
          {row.patternName ?? "Sem padrão"}
        </span>
      </th>
      {row.cells.map((cell) => (
        <GridCell key={cell.date} cell={cell} shift={shifts.get(cell.shiftId ?? "")}
          mark={marks.get(cellKey(row.employeeId, cell.date))} />
      ))}
      <TotalsCells totals={row.totals} holidayBalance={row.holidayBalance} />
    </tr>
  );
}
