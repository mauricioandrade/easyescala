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
