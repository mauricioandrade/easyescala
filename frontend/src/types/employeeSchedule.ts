import type { GridCell, Violation } from "./scheduleGrid";

export type PositionOverride = { position: number; shiftId: string | null };

export type PatternAssignment = {
  id: string;
  patternId: string;
  patternName: string;
  anchorDate: string;
  validFrom: string;
  validTo: string | null;
  overrides: PositionOverride[];
};

export type PatternAssignmentInput = Pick<PatternAssignment, "patternId" | "anchorDate" | "validFrom" | "overrides">;

export type AssignmentPreview = { days: GridCell[]; violations: Violation[] };

export type HolidayOpening = { asOf: string; owedDays: number; holidaysWorkedInYear: number; note: string | null };

export type HolidayBalance = {
  balance: number;
  workedInYear: number;
  opening: HolidayOpening | null;
  entries: { date: string; type: "HOLIDAY_WORKED" | "DAY_OFF" }[];
};
