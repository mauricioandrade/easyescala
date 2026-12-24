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
  open: () => void;
  isExtending: boolean;
  toggleExtending: () => void;
};

export function useGridSelection(size: GridSize, onOpen: () => void): GridSelection {
  const { state, setState, isExtending, toggleExtending, finish } = useSelectionState();
  const clear = () => finish(null);
  const open = () => {
    finish(state.anchor ?? state.focus);
    onOpen();
  };
  const onKeyDown = (event: KeyboardEvent<HTMLTableElement>) => {
    if (event.key === "Enter") open();
    else if (event.key === "Escape") clear();
    else if (isMoveKey(event.key)) {
      const next = move(state, event.key, { ...size, extend: event.shiftKey || isExtending });
      setState(next);
      focusCell(event.currentTarget, next.focus);
    } else return;
    event.preventDefault();
  };
  const onClick = (event: MouseEvent<HTMLTableElement>) => {
    const position = clickedCell(event.target);
    if (position) setState(selectCell(state, position, event.shiftKey || isExtending));
  };
  const area = selectionArea(state);
  return { focus: state.focus, area, onKeyDown, onClick, clear, open, isExtending, toggleExtending };
}

function useSelectionState() {
  const [state, setState] = useState(INITIAL_SELECTION);
  const [isExtending, setIsExtending] = useState(false);
  const toggleExtending = () => setIsExtending(!isExtending);
  const finish = (anchor: Position | null) => {
    setState({ ...state, anchor });
    setIsExtending(false);
  };
  return { state, setState, isExtending, toggleExtending, finish };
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
