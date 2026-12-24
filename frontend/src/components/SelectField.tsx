import type { UseFormRegisterReturn } from "react-hook-form";
import { Label } from "@/components/ui/label";
import { FieldMessage } from "./FieldMessage";

export type SelectOption = { value: string; label: string };

type SelectFieldProps = {
  id: string;
  label: string;
  options: SelectOption[];
  registration: UseFormRegisterReturn;
  error?: string;
};

export const SELECT_CLASS = "h-8 rounded-lg border border-input bg-transparent px-2.5 text-sm outline-none "
  + "focus-visible:border-ring focus-visible:ring-3 focus-visible:ring-ring/50";

export function SelectField({ id, label, options, registration, error }: SelectFieldProps) {
  const { name, onChange, onBlur, ref } = registration;
  const errorId = `${id}-error`;
  return (
    <div className="grid gap-1.5">
      <Label htmlFor={id}>{label}</Label>
      <select id={id} name={name} onChange={onChange} onBlur={onBlur} ref={ref} className={SELECT_CLASS}
        aria-invalid={error ? true : undefined} aria-describedby={error ? errorId : undefined}>
        {options.map((option) => <option key={option.value} value={option.value}>{option.label}</option>)}
      </select>
      <FieldMessage id={errorId} message={error} />
    </div>
  );
}
