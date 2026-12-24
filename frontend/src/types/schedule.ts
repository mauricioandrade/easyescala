export type Weekday = "MONDAY" | "TUESDAY" | "WEDNESDAY" | "THURSDAY" | "FRIDAY" | "SATURDAY" | "SUNDAY";

export type ScheduleSettings = { weekStart: Weekday; commerce: boolean };

export type Shift = {
  id: string;
  code: string;
  name: string;
  start: string;
  end: string;
  sundayStart: string | null;
  sundayEnd: string | null;
  breakMinutes: number;
  breakSlots: string[];
  archived: boolean;
  version: number;
};

export type ShiftInput = Omit<Shift, "id" | "archived" | "version">;

export type SchedulePattern = {
  id: string;
  name: string;
  twelveByThirtySix: boolean;
  positions: (string | null)[];
  archived: boolean;
  version: number;
};

export type SchedulePatternInput = Omit<SchedulePattern, "id" | "archived" | "version">;

export type PatternTemplate = {
  key: string;
  name: string;
  twelveByThirtySix: boolean;
  requiresAgreement: boolean;
  positions: ("WORK" | "REST")[];
};

export type HolidayScope = "NATIONAL" | "STATE" | "MUNICIPAL";

export type Holiday = { id: string | null; date: string; name: string; scope: HolidayScope };

export type HolidayInput = { establishmentId: string; date: string; name: string; scope: HolidayScope };

export type CoverageRequirement = {
  shiftId: string;
  weekday: number;
  saturday: number;
  sunday: number;
  holiday: number;
};
