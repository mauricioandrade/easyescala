import type { UseFormRegisterReturn } from "react-hook-form";
import { Label } from "@/components/ui/label";
import { FieldMessage } from "./FieldMessage";

type TextAreaFieldProps = {
  id: string;
  label: string;
  hint?: string;
  registration: UseFormRegisterReturn;
  error?: string;
};

const TEXTAREA_CLASS = "min-h-20 rounded-lg border border-input bg-transparent px-2.5 py-2 text-sm outline-none "
  + "focus-visible:border-ring focus-visible:ring-3 focus-visible:ring-ring/50 aria-invalid:border-destructive";

export function TextAreaField({ id, label, hint, registration, error }: TextAreaFieldProps) {
  const { name, onChange, onBlur, ref } = registration;
  const hintId = `${id}-hint`;
  const errorId = `${id}-error`;
  const describedBy = [hint && hintId, error && errorId].filter(Boolean).join(" ") || undefined;
  return (
    <div className="grid gap-1.5">
      <Label htmlFor={id}>{label}</Label>
      {hint && <p id={hintId} className="text-xs text-muted-foreground">{hint}</p>}
      <textarea id={id} name={name} onChange={onChange} onBlur={onBlur} ref={ref} className={TEXTAREA_CLASS}
        aria-invalid={error ? true : undefined} aria-describedby={describedBy} />
      <FieldMessage id={errorId} message={error} />
    </div>
  );
}
