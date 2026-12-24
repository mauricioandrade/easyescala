const SATURDAY = 6;
const WEDNESDAY = 3;
const DAYS_IN_WEEK = 7;
const JANUARY = 0;
const FEBRUARY = 1;
const SECOND_WEEK = 8;

export type ScheduleDates = {
  month: string;
  holiday: string;
  holidayDay: number;
  firstTeam: string;
  secondTeam: string;
};

function firstWeekday(from: Date, weekday: number): Date {
  const daysAhead = (weekday - from.getUTCDay() + DAYS_IN_WEEK) % DAYS_IN_WEEK;
  return addDays(from, daysAhead);
}

function addDays(date: Date, days: number): Date {
  const next = new Date(date);
  next.setUTCDate(date.getUTCDate() + days);
  return next;
}

function toIsoDate(date: Date): string {
  return date.toISOString().slice(0, "yyyy-mm-dd".length);
}

/** The next February still to begin: patterns cannot start in the past, and it has no national holidays. */
export function nextFebruary(today: Date = new Date()): ScheduleDates {
  const year = today.getMonth() === JANUARY ? today.getFullYear() : today.getFullYear() + 1;
  const holiday = firstWeekday(new Date(Date.UTC(year, FEBRUARY, SECOND_WEEK)), WEDNESDAY);
  const firstTeam = firstWeekday(new Date(Date.UTC(year, JANUARY, 1)), SATURDAY);
  return {
    month: `${year}-02`,
    holiday: toIsoDate(holiday),
    holidayDay: holiday.getUTCDate(),
    firstTeam: toIsoDate(firstTeam),
    secondTeam: toIsoDate(addDays(firstTeam, DAYS_IN_WEEK)),
  };
}
