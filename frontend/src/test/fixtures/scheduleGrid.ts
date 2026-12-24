import type { GridCell, GridRow, HolidayQueue, KnownWarning, ScheduleGrid, Violation } from "@/types/scheduleGrid";

export const SCHEDULE_ETAG = '"0"';
const DATES = ["2027-02-06", "2027-02-07", "2027-02-08", "2027-02-09"];

export function gridCell(overrides: Partial<GridCell> = {}): GridCell {
  return {
    date: "2027-02-06", kind: "WORK", shiftId: "s-1", start: "05:00", end: "13:00", breakStart: "09:00", locked: null,
    ...overrides,
  };
}

export function gridRow(overrides: Partial<GridRow> = {}): GridRow {
  return {
    employeeId: "emp-1", name: "Ana", jobTitle: "Frentista", patternName: "Frentistas",
    cells: DATES.map((date) => gridCell({ date })),
    totals: { weeks: [{ start: "2027-02-01", minutes: 2100 }, { start: "2027-02-08", minutes: 420 }],
      monthMinutes: 2520, nightMinutes: 480 },
    holidayBalance: 1, ...overrides,
  };
}

export function shortRest(overrides: Partial<Violation> = {}): Violation {
  return {
    key: "k-1", code: "INTER_SHIFT_REST", severity: "LEGAL_WARNING", employeeId: "emp-1",
    dates: ["2027-02-06", "2027-02-07"],
    facts: { restMinutes: 540, requiredMinutes: 660, previousEnd: "2027-02-06T21:00", nextStart: "2027-02-07T06:00" },
    legalSource: "CLT art. 66", known: false, ...overrides,
  };
}

export function scheduleGrid(overrides: Partial<ScheduleGrid> = {}): ScheduleGrid {
  return {
    department: { id: "d-1", name: "Pista" }, month: "2027-02", status: "DRAFT", publishedAt: null, publishedBy: null,
    settings: { weekStart: "MONDAY" },
    days: [
      { date: "2027-02-06", dayType: "SATURDAY", holidayName: null },
      { date: "2027-02-07", dayType: "SUNDAY", holidayName: null },
      { date: "2027-02-08", dayType: "WEEKDAY", holidayName: null },
      { date: "2027-02-09", dayType: "HOLIDAY", holidayName: "Aniversário da cidade" },
    ],
    shifts: [{ id: "s-1", code: "M", name: "Manhã", archived: false },
      { id: "s-2", code: "T", name: "Tarde", archived: false }],
    rows: [gridRow()],
    coverage: [{ date: "2027-02-06", shiftId: "s-1", required: 2, scheduled: 1,
      breakGaps: [{ time: "09:00", working: 0 }] }],
    violations: [shortRest()], previousMonthScheduled: true, ...overrides,
  };
}

export function holidayQueue(overrides: Partial<HolidayQueue> = {}): HolidayQueue {
  return {
    date: "2027-02-09", holidayName: "Aniversário da cidade",
    byShift: [{ shiftId: "s-1", needed: 1, suggested: ["emp-2"] }],
    order: [{ employeeId: "emp-2", name: "Bruno", workedInYear: 0, workedLast: false },
      { employeeId: "emp-1", name: "Ana", workedInYear: 1, workedLast: true }], ...overrides,
  };
}

export function knownWarning(overrides: Partial<KnownWarning> = {}): KnownWarning {
  return {
    id: "kw-1", ruleCode: "INTER_SHIFT_REST", employees: [{ id: "emp-1", name: "Ana" }],
    reason: "acordo entre os frentistas", createdBy: "u-1", createdAt: "2027-01-10T12:00:00Z", ...overrides,
  };
}
