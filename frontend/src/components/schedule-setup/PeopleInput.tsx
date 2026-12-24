import { useId } from "react";
import type { UseFormRegisterReturn } from "react-hook-form";
import { Input } from "@/components/ui/input";
import { FieldMessage } from "../FieldMessage";

type PeopleInputProps = { label: string; registration: UseFormRegisterReturn; error?: string };

export function PeopleInput({ label, registration, error }: PeopleInputProps) {
  const { name, onChange, onBlur, ref } = registration;
  const errorId = useId();
  return (
    <div className="grid gap-1">
      <Input aria-label={label} inputMode="numeric" autoComplete="off" className="w-16 tabular-nums"
        aria-invalid={error ? true : undefined} aria-describedby={error ? errorId : undefined}
        name={name} onChange={onChange} onBlur={onBlur} ref={ref} />
      <FieldMessage id={errorId} message={error} />
    </div>
  );
}
