import type { UseFormRegisterReturn } from "react-hook-form";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { FieldMessage } from "./FieldMessage";

type TextFieldProps = {
  id: string;
  label: string;
  registration: UseFormRegisterReturn;
  type?: "text" | "email" | "number" | "date" | "time";
  inputMode?: "numeric" | "text";
  autoComplete?: string;
  error?: string;
};

export function TextField(
  { id, label, registration, type = "text", inputMode, autoComplete, error }: TextFieldProps,
) {
  const { name, onChange, onBlur, ref } = registration;
  const errorId = `${id}-error`;
  return (
    <div className="grid gap-1.5">
      <Label htmlFor={id}>{label}</Label>
      <Input id={id} type={type} inputMode={inputMode} autoComplete={autoComplete}
        aria-invalid={error ? true : undefined} aria-describedby={error ? errorId : undefined}
        name={name} onChange={onChange} onBlur={onBlur} ref={ref} />
      <FieldMessage id={errorId} message={error} />
    </div>
  );
}
