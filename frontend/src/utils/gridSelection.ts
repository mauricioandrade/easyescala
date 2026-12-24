import type { GridCell, ScheduleGrid } from "@/types/scheduleGrid";

export type Position = { row: number; col: number };
export type GridSize = { rows: number; cols: number };
export type SelectionState = { focus: Position; anchor: Position | null };
export type SelectionArea = { top: number; bottom: number; left: number; right: number };
export type SelectedDay = { employeeId: string; cell: GridCell };

export const INITIAL_SELECTION: SelectionState = { focus: { row: 0, col: 0 }, anchor: null };

const STEPS: Record<string, Position> = {
  ArrowUp: { row: -1, col: 0 },
  ArrowDown: { row: 1, col: 0 },
  ArrowLeft: { row: 0, col: -1 },
  ArrowRight: { row: 0, col: 1 },
  Home: { row: 0, col: -Infinity },
  End: { row: 0, col: Infinity },
};

export function isMoveKey(key: string): boolean {
  return key in STEPS;
}

export function move({ focus, anchor }: SelectionState, key: string, options: GridSize & { extend: boolean }):
  SelectionState {
  const step = STEPS[key] ?? { row: 0, col: 0 };
  const next = { row: clamp(focus.row + step.row, options.rows), col: clamp(focus.col + step.col, options.cols) };
  return selectCell({ focus, anchor }, next, options.extend);
}

export function selectCell({ focus, anchor }: SelectionState, cell: Position, extend: boolean): SelectionState {
  return { focus: cell, anchor: extend ? (anchor ?? focus) : cell };
}

export function selectionArea({ focus, anchor }: SelectionState): SelectionArea | null {
  if (!anchor) return null;
  return {
    top: Math.min(focus.row, anchor.row), bottom: Math.max(focus.row, anchor.row),
    left: Math.min(focus.col, anchor.col), right: Math.max(focus.col, anchor.col),
  };
}

export function isInside(area: SelectionArea | null, { row, col }: Position): boolean {
  return area !== null && row >= area.top && row <= area.bottom && col >= area.left && col <= area.right;
}

export function selectedDays(grid: ScheduleGrid, area: SelectionArea | null): SelectedDay[] {
  if (!area) return [];
  return grid.rows.slice(area.top, area.bottom + 1).flatMap(({ employeeId, cells }) =>
    cells.slice(area.left, area.right + 1).map((cell) => ({ employeeId, cell })));
}

export function daysCount(count: number): string {
  return count === 1 ? "1 dia" : `${count} dias`;
}

function clamp(value: number, length: number): number {
  return Math.max(0, Math.min(value, length - 1));
}
