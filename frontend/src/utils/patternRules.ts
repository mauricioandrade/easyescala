import { z } from "zod";
import type { SelectOption } from "@/components/SelectField";
import type { PatternTemplate, SchedulePattern, SchedulePatternInput, Shift } from "@/types/schedule";

export const MAX_CYCLE_DAYS = 56;
const REST = "";
const REST_OPTION: SelectOption = { value: REST, label: "Folga" };
const ARCHIVED_SHIFT = "Turno arquivado";

export const patternSchema = z.object({
  name: z.string().trim().min(1, "Informe o nome.").max(60, "Use até 60 caracteres."),
  twelveByThirtySix: z.boolean(),
  positions: z.array(z.object({ shiftId: z.string() }))
    .min(1, "O ciclo precisa ter pelo menos 1 dia.")
    .max(MAX_CYCLE_DAYS, `O ciclo pode ter no máximo ${MAX_CYCLE_DAYS} dias.`),
});

export type PatternValues = z.infer<typeof patternSchema>;

export const NEW_DAY: PatternValues["positions"][number] = { shiftId: REST };

export function patternDefaults(pattern?: SchedulePattern): PatternValues {
  return {
    name: pattern?.name ?? "",
    twelveByThirtySix: pattern?.twelveByThirtySix ?? false,
    positions: pattern?.positions.map((shiftId) => ({ shiftId: shiftId ?? REST })) ?? [],
  };
}

export function toPatternInput(values: PatternValues): SchedulePatternInput {
  return { ...values, positions: values.positions.map(({ shiftId }) => shiftId || null) };
}

export function fromTemplate(template: PatternTemplate, shiftId: string, currentName: string): PatternValues {
  return {
    name: currentName.trim() || template.name,
    twelveByThirtySix: template.twelveByThirtySix,
    positions: template.positions.map((day) => ({ shiftId: day === "WORK" ? shiftId : REST })),
  };
}

export function shiftSelectOptions(shifts: Shift[]): SelectOption[] {
  return shifts.map((shift) => ({ value: shift.id, label: `${shift.code} · ${shift.name}` }));
}

export function dayOptions(shifts: Shift[], usedShiftIds: (string | null)[]): SelectOption[] {
  const active = new Set(shifts.map((shift) => shift.id));
  const missing = [...new Set(usedShiftIds)].filter((id) => id !== null && !active.has(id));
  return [REST_OPTION, ...shiftSelectOptions(shifts),
    ...missing.map((id) => ({ value: id ?? REST, label: ARCHIVED_SHIFT }))];
}

export function describeCycle(pattern: SchedulePattern, shifts: Shift[]): string {
  const codes = new Map(shifts.map((shift) => [shift.id, shift.code]));
  return pattern.positions.map((id) => (id ? codes.get(id) ?? "?" : "F")).join(" ");
}

export function cycleLength(days: number): string {
  return days === 1 ? "1 dia" : `${days} dias`;
}
