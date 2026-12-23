import type { ScheduleSettings, Shift } from "@/types/schedule";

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
