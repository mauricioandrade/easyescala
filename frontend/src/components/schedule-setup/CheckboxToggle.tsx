import { useId } from "react";

type CheckboxToggleProps = { label: string; checked: boolean; onChange: (checked: boolean) => void };

export function CheckboxToggle({ label, checked, onChange }: CheckboxToggleProps) {
  const id = useId();
  return (
    <div className="flex items-center gap-2 text-sm">
      <input id={id} type="checkbox" className="size-4 accent-primary" checked={checked}
        onChange={(event) => onChange(event.target.checked)} />
      <label htmlFor={id}>{label}</label>
    </div>
  );
}
