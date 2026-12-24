import { z } from "zod";
import type { Shift, ShiftInput } from "@/types/schedule";

const TIME = /^([01]\d|2[0-3]):[0-5]\d$/;
const TIME_MESSAGE = "Use o formato HH:MM, como 06:00.";
const optionalTime = z.string().trim().refine((value) => value === "" || TIME.test(value), TIME_MESSAGE);

export const shiftSchema = z.object({
  code: z.string().trim().regex(/^[A-Za-z0-9]{1,6}$/, "Use de 1 a 6 letras ou números."),
  name: z.string().trim().min(1, "Informe o nome.").max(60, "Use até 60 caracteres."),
  start: z.string().trim().regex(TIME, TIME_MESSAGE),
  end: z.string().trim().regex(TIME, TIME_MESSAGE),
  sundayStart: optionalTime,
  sundayEnd: optionalTime,
  breakMinutes: z.string().trim().regex(/^\d{1,3}$/, "Informe o intervalo em minutos, como 60."),
  breakSlots: z.string().trim().refine((value) => splitSlots(value).every((slot) => TIME.test(slot)),
    "Separe os horários por vírgula, como 09:00, 09:15."),
});

export type ShiftValues = z.infer<typeof shiftSchema>;

export const SHIFT_FIELDS = ["code", "name", "start", "end", "sundayStart", "sundayEnd", "breakMinutes",
  "breakSlots"] as const;

export function splitSlots(value: string): string[] {
  return value.split(",").map((slot) => slot.trim()).filter((slot) => slot !== "");
}

export function shiftDefaults(shift?: Shift): ShiftValues {
  return {
    code: shift?.code ?? "", name: shift?.name ?? "", start: shift?.start ?? "", end: shift?.end ?? "",
    sundayStart: shift?.sundayStart ?? "", sundayEnd: shift?.sundayEnd ?? "",
    breakMinutes: String(shift?.breakMinutes ?? 60), breakSlots: shift?.breakSlots.join(", ") ?? "",
  };
}

export function toShiftInput(values: ShiftValues): ShiftInput {
  return {
    ...values,
    code: values.code.toUpperCase(),
    breakMinutes: Number(values.breakMinutes),
    sundayStart: values.sundayStart || null,
    sundayEnd: values.sundayEnd || null,
    breakSlots: splitSlots(values.breakSlots),
  };
}

export function shiftHours(start: string, end: string): string {
  if (end === start) return `${start}–${end} (24 h)`;
  return end < start ? `${start}–${end} (dia seguinte)` : `${start}–${end}`;
}
