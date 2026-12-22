import type { UseFormRegisterReturn } from "react-hook-form";

type CheckboxFieldProps = {
  id: string;
  label: string;
  registration: UseFormRegisterReturn;
  hint?: string;
  disabled?: boolean;
};

export function CheckboxField({ id, label, registration, hint, disabled }: CheckboxFieldProps) {
  const { name, onChange, onBlur, ref } = registration;
  const hintId = `${id}-hint`;
  return (
    <div className="grid gap-1">
      <div className="flex items-center gap-2 text-sm">
        <input id={id} type="checkbox" className="size-4 accent-primary" name={name} onChange={onChange}
          onBlur={onBlur} ref={ref} disabled={disabled} aria-describedby={hint ? hintId : undefined} />
        <label htmlFor={id}>{label}</label>
      </div>
      {hint && <p id={hintId} className="text-sm text-muted-foreground">{hint}</p>}
    </div>
  );
}
