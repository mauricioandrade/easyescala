import { type KeyboardEvent, type MouseEvent, useState } from "react";
import {
  type GridSize, INITIAL_SELECTION, isMoveKey, move, type Position, selectCell, type SelectionArea, selectionArea,
} from "@/utils/gridSelection";

export type GridSelection = {
  focus: Position;
  area: SelectionArea | null;
  onKeyDown: (event: KeyboardEvent<HTMLTableElement>) => void;
  onClick: (event: MouseEvent<HTMLTableElement>) => void;
  clear: () => void;
};

export function useGridSelection(size: GridSize, onOpen: () => void): GridSelection {
  const [state, setState] = useState(INITIAL_SELECTION);
  const clear = () => setState({ ...state, anchor: null });
  const open = () => {
    if (!state.anchor) setState(selectCell(state, state.focus, false));
    onOpen();
  };
  const onKeyDown = (event: KeyboardEvent<HTMLTableElement>) => {
    if (event.key === "Enter") open();
    else if (event.key === "Escape") clear();
    else if (isMoveKey(event.key)) {
      const next = move(state, event.key, { ...size, extend: event.shiftKey });
      setState(next);
      focusCell(event.currentTarget, next.focus);
    } else return;
    event.preventDefault();
  };
  const onClick = (event: MouseEvent<HTMLTableElement>) => {
    const position = clickedCell(event.target);
    if (position) setState(selectCell(state, position, event.shiftKey));
  };
  return { focus: state.focus, area: selectionArea(state), onKeyDown, onClick, clear };
}

function focusCell(table: HTMLTableElement, { row, col }: Position): void {
  const cell = table.querySelector<HTMLElement>(`[data-row="${row}"][data-col="${col}"]`);
  cell?.focus({ preventScroll: true });
  cell?.scrollIntoView({ block: "nearest", inline: "nearest" });
}

function clickedCell(target: EventTarget): Position | null {
  const cell = target instanceof Element ? target.closest<HTMLElement>("[data-row]") : null;
  return cell ? { row: Number(cell.dataset.row), col: Number(cell.dataset.col) } : null;
}
