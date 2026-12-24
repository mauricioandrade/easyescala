import type { AssignmentPreview, HolidayBalance, PatternAssignment } from "@/types/employeeSchedule";
import { gridCell, shortRest } from "./scheduleGrid";

export function patternAssignment(overrides: Partial<PatternAssignment> = {}): PatternAssignment {
  return {
    id: "pa-1", patternId: "p-1", patternName: "Frentistas", anchorDate: "2027-01-02", validFrom: "2027-01-02",
    validTo: null, overrides: [], ...overrides,
  };
}

export function assignmentPreview(overrides: Partial<AssignmentPreview> = {}): AssignmentPreview {
  return {
    days: [gridCell(), gridCell({ date: "2027-02-07", kind: "REST", shiftId: null, start: null, end: null })],
    violations: [shortRest({
      code: "CONSECUTIVE_WORK_DAYS", legalSource: "CLT art. 67",
      facts: { workDays: 9, maxWorkDays: 6, from: "2027-02-06", to: "2027-02-14" },
    })],
    ...overrides,
  };
}

export function holidayBalance(overrides: Partial<HolidayBalance> = {}): HolidayBalance {
  return {
    balance: 2, workedInYear: 3,
    opening: { asOf: "2027-01-01", owedDays: 2, holidaysWorkedInYear: 1, note: "Planilha" },
    entries: [{ date: "2027-02-09", type: "HOLIDAY_WORKED" }, { date: "2027-02-12", type: "DAY_OFF" }], ...overrides,
  };
}
