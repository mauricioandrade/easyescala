import type { FieldErrors, UseFormRegister } from "react-hook-form";
import type { ShiftValues } from "@/utils/shiftRules";
import { TextField } from "../TextField";

type ShiftFieldsProps = { id: string; register: UseFormRegister<ShiftValues>; errors: FieldErrors<ShiftValues> };

export function ShiftFields({ id, register, errors }: ShiftFieldsProps) {
  const field = (name: keyof ShiftValues, label: string, type: "text" | "time" = "text") => (
    <TextField id={`${id}-${name}`} label={label} type={type} registration={register(name)}
      error={errors[name]?.message} />
  );
  return (
    <div className="grid gap-4 sm:grid-cols-2">
      {field("code", "Código")}
      {field("name", "Nome")}
      {field("start", "Início", "time")}
      {field("end", "Fim", "time")}
      {field("sundayStart", "Início em domingo e feriado (opcional)", "time")}
      {field("sundayEnd", "Fim em domingo e feriado (opcional)", "time")}
      {field("breakMinutes", "Intervalo (minutos)")}
      {field("breakSlots", "Horários do café (separados por vírgula)")}
    </div>
  );
}
