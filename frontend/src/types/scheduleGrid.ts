import type { Weekday } from "./schedule";

export type ScheduleStatus = "DRAFT" | "PUBLISHED" | "SUPERSEDED";
export type DayType = "WEEKDAY" | "SATURDAY" | "SUNDAY" | "HOLIDAY";
export type DayKind = "UNSET" | "WORK" | "REST" | "HOLIDAY_OFF" | "VACATION" | "MEDICAL_LEAVE" | "OTHER_LEAVE";
export type LockReason = "BEFORE_ADMISSION" | "DISMISSED" | "OTHER_DEPARTMENT";
export type Severity = "BLOCKING" | "LEGAL_WARNING" | "ADVISORY";
export type RuleCode =
  | "SHIFT_OVERLAP" | "OUTSIDE_EMPLOYMENT" | "WORK_ON_ABSENCE" | "INTER_SHIFT_REST" | "CONSECUTIVE_WORK_DAYS"
  | "DAILY_HOURS" | "WEEKLY_REST" | "WEEKLY_HOURS" | "MONTHLY_AVERAGE" | "INTRA_SHIFT_BREAK" | "SUNDAY_OFF"
  | "HOLIDAY_COMPENSATION" | "COVERAGE" | "BREAK_COVERAGE";

export type GridDay = { date: string; dayType: DayType; holidayName: string | null };
export type ShiftRef = { id: string; code: string; name: string; archived: boolean };

export type GridCell = {
  date: string;
  kind: DayKind | null;
  shiftId: string | null;
  start: string | null;
  end: string | null;
  breakStart: string | null;
  locked: LockReason | null;
};

export type GridTotals = { weeks: { start: string; minutes: number }[]; monthMinutes: number; nightMinutes: number };

export type GridRow = {
  employeeId: string;
  name: string;
  jobTitle: string;
  patternName: string | null;
  cells: GridCell[];
  totals: GridTotals;
  holidayBalance: number;
};

export type GridCoverage = {
  date: string;
  shiftId: string;
  required: number;
  scheduled: number;
  breakGaps: { time: string; working: number }[];
};

export type ViolationFacts = Record<string, unknown>;

export type Violation = {
  key: string;
  code: RuleCode;
  severity: Severity;
  employeeId: string | null;
  dates: string[];
  facts: ViolationFacts;
  legalSource: string | null;
  known: boolean;
};

export type ScheduleGrid = {
  department: { id: string; name: string };
  month: string;
  status: ScheduleStatus;
  publishedAt: string | null;
  publishedBy: { id: string; name: string } | null;
  settings: { weekStart: Weekday };
  days: GridDay[];
  shifts: ShiftRef[];
  rows: GridRow[];
  coverage: GridCoverage[];
  violations: Violation[];
  previousMonthScheduled: boolean;
};

export type ScheduleRef = { departmentId: string; month: string };

export type DayValue = { kind: Exclude<DayKind, "UNSET">; shiftId: string | null; breakStart: string | null };

export type DayChange = DayValue & { employeeId: string; date: string };

export type HolidayQueue = {
  date: string;
  holidayName: string;
  byShift: { shiftId: string; needed: number; suggested: string[] }[];
  order: { employeeId: string; name: string; workedInYear: number; workedLast: boolean }[];
};

export type KnownWarning = {
  id: string;
  ruleCode: RuleCode;
  employees: { id: string; name: string }[];
  reason: string;
  createdBy: string;
  createdAt: string;
};

export type KnownWarningInput = { ruleCode: RuleCode; employeeIds: string[]; reason: string };
