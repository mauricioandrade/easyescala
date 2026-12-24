import { z } from "zod";
import type { HolidayBalance, HolidayOpening } from "@/types/employeeSchedule";

const MAX_DAYS = 365;
const DAYS_MESSAGE = `Use um número de 0 a ${MAX_DAYS}.`;
const days = z.string().trim().regex(/^\d{1,3}$/, DAYS_MESSAGE).refine((value) => Number(value) <= MAX_DAYS,
  DAYS_MESSAGE);

export const openingSchema = z.object({
  asOf: z.string().min(1, "Informe a data."),
  owedDays: days,
  holidaysWorkedInYear: days,
  note: z.string().trim().max(500, "Use até 500 caracteres."),
});

export type OpeningValues = z.infer<typeof openingSchema>;

export const OPENING_FIELDS = ["asOf", "owedDays", "holidaysWorkedInYear", "note"] as const;

export function openingDefaults(opening: HolidayOpening | null): OpeningValues {
  return {
    asOf: opening?.asOf ?? "", owedDays: String(opening?.owedDays ?? 0),
    holidaysWorkedInYear: String(opening?.holidaysWorkedInYear ?? 0), note: opening?.note ?? "",
  };
}

export function toOpening(values: OpeningValues): HolidayOpening {
  return {
    asOf: values.asOf, owedDays: Number(values.owedDays),
    holidaysWorkedInYear: Number(values.holidaysWorkedInYear), note: values.note || null,
  };
}

export function balanceLabel(balance: number): string {
  if (balance === 0) return "Nenhuma folga devida";
  const count = Math.abs(balance);
  const noun = count === 1 ? "folga" : "folgas";
  if (balance < 0) return `${count} ${noun} ${count === 1 ? "adiantada" : "adiantadas"}`;
  return `${count} ${noun} ${count === 1 ? "devida" : "devidas"}`;
}

export function latestEntries({ entries }: HolidayBalance, limit: number): HolidayBalance["entries"] {
  return entries.toSorted((first, second) => second.date.localeCompare(first.date)).slice(0, limit);
}
