import { addMonths, format, parseISO } from "date-fns";
import { ptBR } from "date-fns/locale";

const MONTH = /^\d{4}-(0[1-9]|1[0-2])$/;
const WEEKDAYS = ["dom", "seg", "ter", "qua", "qui", "sex", "sáb"];

export function isMonth(value: string): boolean {
  return MONTH.test(value);
}

export function currentMonth(): string {
  return format(new Date(), "yyyy-MM");
}

export function shiftMonth(month: string, amount: number): string {
  return format(addMonths(parseISO(`${month}-01`), amount), "yyyy-MM");
}

export function monthLabel(month: string): string {
  return format(parseISO(`${month}-01`), "MMMM 'de' yyyy", { locale: ptBR });
}

export function weekdayLabel(date: string): string {
  return WEEKDAYS[parseISO(date).getDay()] ?? "";
}

export function dayNumber(date: string): string {
  return String(parseISO(date).getDate());
}

export function shortDate(date: string): string {
  return format(parseISO(date), "dd/MM");
}

export function longDate(date: string): string {
  return format(parseISO(date), "EEEE, d 'de' MMMM", { locale: ptBR });
}

export function weekdayTime(dateTime: string): string {
  return `${weekdayLabel(dateTime)} ${format(parseISO(dateTime), "HH:mm")}`;
}

export function hoursLabel(minutes: number): string {
  const hours = Math.floor(minutes / 60);
  const rest = minutes % 60;
  if (rest === 0) return `${hours} h`;
  return hours === 0 ? `${rest} min` : `${hours}h${String(rest).padStart(2, "0")}`;
}
