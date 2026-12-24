import { z } from "zod";
import type { CoverageRequirement, Shift } from "@/types/schedule";

const PEOPLE_MESSAGE = "Use um número de 0 a 999.";
const people = z.string().trim().regex(/^\d{1,3}$/, PEOPLE_MESSAGE);

export const coverageSchema = z.object({
  rows: z.array(z.object({
    shiftId: z.string(), weekday: people, saturday: people, sunday: people, holiday: people,
  })),
});

export type CoverageValues = z.infer<typeof coverageSchema>;
export type CoverageDay = "weekday" | "saturday" | "sunday" | "holiday";

export const COVERAGE_DAYS: { key: CoverageDay; label: string }[] = [
  { key: "weekday", label: "Dia útil" },
  { key: "saturday", label: "Sábado" },
  { key: "sunday", label: "Domingo" },
  { key: "holiday", label: "Feriado" },
];

export function coverageDefaults(shifts: Shift[], requirements: CoverageRequirement[]): CoverageValues {
  const byShift = new Map(requirements.map((requirement) => [requirement.shiftId, requirement]));
  const rows = shifts.map(({ id }) => {
    const saved = byShift.get(id);
    return {
      shiftId: id, weekday: String(saved?.weekday ?? 0), saturday: String(saved?.saturday ?? 0),
      sunday: String(saved?.sunday ?? 0), holiday: String(saved?.holiday ?? 0),
    };
  });
  return { rows };
}

export function toCoverage(values: CoverageValues): CoverageRequirement[] {
  return values.rows.map((row) => ({
    shiftId: row.shiftId, weekday: Number(row.weekday), saturday: Number(row.saturday), sunday: Number(row.sunday),
    holiday: Number(row.holiday),
  }));
}
