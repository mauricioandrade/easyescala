import type { PatternTemplate, SchedulePattern, ScheduleSettings, Shift } from "@/types/schedule";

export const SETTINGS_ETAG = '"0"';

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
  { key: "5x2", name: "5x2", twelveByThirtySix: false,
    positions: ["WORK", "WORK", "WORK", "WORK", "WORK", "REST", "REST"] },
  { key: "12x36", name: "12x36", twelveByThirtySix: true, positions: ["WORK", "REST"] },
];
