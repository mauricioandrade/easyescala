import type { Position } from "./gridSelection";

export function focusDayCell(container: HTMLElement, { row, col }: Position): void {
  focusCell(container.querySelector<HTMLElement>(`[data-row="${row}"][data-col="${col}"]`));
}

export function focusCoverageCell(container: HTMLElement, shiftId: string, col: number): void {
  focusCell(container.querySelector<HTMLElement>(`[data-coverage="${CSS.escape(shiftId)}"][data-col="${col}"]`));
}

function focusCell(cell: HTMLElement | null): void {
  cell?.focus({ preventScroll: true });
  cell?.scrollIntoView({ block: "nearest", inline: "nearest" });
}
