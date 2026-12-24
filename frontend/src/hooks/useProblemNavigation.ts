import { type RefObject, useRef } from "react";
import type { ScheduleGrid } from "@/types/scheduleGrid";
import { focusCoverageCell, focusDayCell } from "@/utils/focusCell";
import type { Position } from "@/utils/gridSelection";
import { problemCell, type ProblemPlace } from "@/utils/problemCell";

type ProblemNavigation = { boardRef: RefObject<HTMLDivElement | null>; goToProblem: (place: ProblemPlace) => void };

export function useProblemNavigation(grid: ScheduleGrid, onDay?: (position: Position) => void): ProblemNavigation {
  const boardRef = useRef<HTMLDivElement>(null);
  const goToProblem = (place: ProblemPlace) => {
    const cell = problemCell(grid, place);
    if (!cell || !boardRef.current) return;
    if (cell.kind === "coverage") return focusCoverageCell(boardRef.current, cell.shiftId, cell.col);
    onDay?.(cell.position);
    focusDayCell(boardRef.current, cell.position);
  };
  return { boardRef, goToProblem };
}
