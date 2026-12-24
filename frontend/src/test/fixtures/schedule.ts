import type {
  CoverageRequirement, Holiday, PatternTemplate, SchedulePattern, ScheduleSettings, Shift,
} from "@/types/schedule";

export const SETTINGS_ETAG = '"0"';
export const COVERAGE_ETAG = '"7"';

export function shift(overrides: Partial<Shift> = {}): Shift {
  return {
    id: "s-1",
    code: "M",
    name: "Manhã",
    start: "05:00",
    end: "13:00",
    sundayStart: "06:00",
    sundayEnd: "13:00",
    breakMinutes: 60,
    breakSlots: ["09:00", "09:15"],
    archived: false,
    version: 0,
    ...overrides,
  };
}

export function scheduleSettings(overrides: Partial<ScheduleSettings> = {}): ScheduleSettings {
  return { weekStart: "MONDAY", commerce: false, ...overrides };
}

export function schedulePattern(overrides: Partial<SchedulePattern> = {}): SchedulePattern {
  return {
    id: "p-1", name: "Frentistas", twelveByThirtySix: false, positions: ["s-1", "s-1", null], archived: false,
    version: 2, ...overrides,
  };
}

export const PATTERN_TEMPLATES: PatternTemplate[] = [
  { key: "5x2", name: "5x2", twelveByThirtySix: false, requiresAgreement: false,
    positions: ["WORK", "WORK", "WORK", "WORK", "WORK", "REST", "REST"] },
  { key: "12x36", name: "12x36", twelveByThirtySix: true, requiresAgreement: false, positions: ["WORK", "REST"] },
  { key: "24x48", name: "24x48", twelveByThirtySix: false, requiresAgreement: true,
    positions: ["WORK", "REST", "REST"] },
];

export const NATIONAL_HOLIDAY: Holiday = { id: null, date: "2026-12-25", name: "Natal", scope: "NATIONAL" };

export function holiday(overrides: Partial<Holiday> = {}): Holiday {
  return { id: "h-1", date: "2026-07-16", name: "Nossa Senhora do Carmo", scope: "MUNICIPAL", ...overrides };
}

export function coverageRequirement(overrides: Partial<CoverageRequirement> = {}): CoverageRequirement {
  return { shiftId: "s-1", weekday: 3, saturday: 2, sunday: 2, holiday: 1, ...overrides };
}
