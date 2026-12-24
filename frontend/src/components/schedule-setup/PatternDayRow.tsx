import { XIcon } from "lucide-react";
import type { UseFormRegisterReturn } from "react-hook-form";
import { Button } from "@/components/ui/button";
import { SELECT_CLASS, type SelectOption } from "../SelectField";

type PatternDayRowProps = {
  id: string;
  day: number;
  options: SelectOption[];
  registration: UseFormRegisterReturn;
  onRemove: () => void;
};

export function PatternDayRow({ id, day, options, registration, onRemove }: PatternDayRowProps) {
  const { name, onChange, onBlur, ref } = registration;
  return (
    <li className="grid grid-cols-[4rem_1fr_auto] items-center gap-2">
      <label htmlFor={id} className="text-sm">Dia {day}</label>
      <select id={id} name={name} onChange={onChange} onBlur={onBlur} ref={ref} className={SELECT_CLASS}>
        {options.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
      </select>
      <Button type="button" variant="ghost" size="icon-sm" aria-label={`Remover dia ${day}`} onClick={onRemove}>
        <XIcon aria-hidden="true" />
      </Button>
    </li>
  );
}
