import type { UseFormRegisterReturn } from "react-hook-form";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { FieldMessage } from "../FieldMessage";

type CpfFieldProps = { id: string; registration: UseFormRegisterReturn; error?: string };

const CPF_MASK_LENGTH = 14;

export function CpfField({ id, registration, error }: CpfFieldProps) {
  const { name, onChange, onBlur, ref } = registration;
  const hintId = `${id}-hint`;
  const errorId = `${id}-error`;
  return (
    <div className="grid gap-1.5">
      <Label htmlFor={id}>CPF</Label>
      <Input id={id} inputMode="numeric" autoComplete="off" maxLength={CPF_MASK_LENGTH} placeholder="000.000.000-00"
        aria-invalid={error ? true : undefined} aria-describedby={error ? `${hintId} ${errorId}` : hintId}
        name={name} onChange={onChange} onBlur={onBlur} ref={ref} />
      <p id={hintId} className="text-sm text-muted-foreground">Digite só os números; a pontuação entra sozinha.</p>
      <FieldMessage id={errorId} message={error} />
    </div>
  );
}
