import type { GridCell, Severity, ShiftRef } from "@/types/scheduleGrid";

const SHIFT_TONES = [
  "bg-sky-100 text-sky-950",
  "bg-amber-100 text-amber-950",
  "bg-indigo-200 text-indigo-950",
  "bg-teal-100 text-teal-950",
  "bg-fuchsia-100 text-fuchsia-950",
  "bg-lime-100 text-lime-950",
];

const LOCKED_TONE = "bg-[repeating-linear-gradient(135deg,var(--muted)_0_3px,transparent_3px_7px)]";
const ABSENCE_TONE = "border border-dashed border-foreground/40 text-xs";

export const CELL_FOCUS_CLASS = "scroll-mt-14 scroll-ml-36 sm:scroll-ml-56 focus:outline-2 "
  + "focus:-outline-offset-2 focus:outline-foreground";

export const MARK_CLASSES: Record<Severity, string> = {
  BLOCKING: "size-2.5 bg-red-700",
  LEGAL_WARNING: "border-t-10 border-l-10 border-t-red-600 border-l-transparent",
  ADVISORY: "size-2 rounded-full bg-amber-600",
};

export type TonedShift = ShiftRef & { tone: string };

/** Colors follow the shift order, so two shifts of the same schedule only repeat one after all were used. */
export function toneShifts(shifts: ShiftRef[]): TonedShift[] {
  return shifts.map((shift, index) => ({ ...shift, tone: SHIFT_TONES[index % SHIFT_TONES.length] ?? "" }));
}

export function cellTone(cell: GridCell, shift?: TonedShift): string {
  if (cell.locked) return LOCKED_TONE;
  if (cell.kind === "WORK") return shift?.tone ?? "";
  if (cell.kind === "REST" || cell.kind === "UNSET") return "text-muted-foreground";
  return ABSENCE_TONE;
}
