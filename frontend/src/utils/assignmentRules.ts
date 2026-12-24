import { addDays, format, parseISO } from "date-fns";
import { z } from "zod";
import type { PatternAssignment, PatternAssignmentInput } from "@/types/employeeSchedule";
import type { SchedulePattern } from "@/types/schedule";
import { formatDate } from "./formatDate";
import { shortDate, weekdayLabel } from "./scheduleMonth";

const requiredDate = z.string().min(1, "Informe a data.");

export const assignmentSchema = z.object({
  patternId: z.string().min(1, "Escolha o padrão."),
  anchorDate: requiredDate,
  validFrom: requiredDate,
  days: z.array(z.object({ shiftId: z.string() })),
});

export type AssignmentValues = z.infer<typeof assignmentSchema>;

export const ASSIGNMENT_FIELDS = ["patternId", "anchorDate", "validFrom"] as const;

export function patternDays(pattern?: SchedulePattern): AssignmentValues["days"] {
  return pattern?.positions.map((shiftId) => ({ shiftId: shiftId ?? "" })) ?? [];
}

export function assignmentDefaults(patterns: SchedulePattern[], current?: PatternAssignment): AssignmentValues {
  const pattern = patterns.find(({ id }) => id === current?.patternId);
  const changed = new Map(current?.overrides.map(({ position, shiftId }) => [position, shiftId ?? ""]));
  return {
    patternId: pattern?.id ?? "",
    anchorDate: pattern ? (current?.anchorDate ?? "") : "",
    validFrom: format(new Date(), "yyyy-MM-dd"),
    days: patternDays(pattern).map((day, index) => ({ shiftId: changed.get(index) ?? day.shiftId })),
  };
}

export function toAssignmentInput(values: AssignmentValues, pattern?: SchedulePattern): PatternAssignmentInput {
  const { patternId, anchorDate, validFrom, days } = values;
  const overrides = days.map(({ shiftId }, position) => ({ position, shiftId: shiftId || null }))
    .filter(({ position, shiftId }) => shiftId !== pattern?.positions[position]);
  return { patternId, anchorDate, validFrom, overrides };
}

export function cycleDayLabel(index: number, anchorDate: string): string {
  if (!anchorDate) return `Dia ${index + 1}`;
  const date = format(addDays(parseISO(anchorDate), index), "yyyy-MM-dd");
  return `Dia ${index + 1} (${weekdayLabel(date)} ${shortDate(date)})`;
}

export function latestFirst(assignments: PatternAssignment[]): PatternAssignment[] {
  return assignments.toSorted((first, second) => second.validFrom.localeCompare(first.validFrom));
}

export function describeAssignment({ patternName, validFrom, validTo, overrides }: PatternAssignment): string {
  const period = validTo ? `de ${formatDate(validFrom)} a ${formatDate(validTo)}` : `desde ${formatDate(validFrom)}`;
  const changes = overrides.length === 1 ? ", com 1 dia ajustado" : `, com ${overrides.length} dias ajustados`;
  return `${patternName}, ${period}${overrides.length > 0 ? changes : ""}`;
}
