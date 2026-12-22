import type { UseFormRegisterReturn } from "react-hook-form";
import { useDepartmentOptions } from "@/hooks/useDepartmentOptions";
import { FieldMessage } from "../FieldMessage";

type DepartmentCheckboxListProps = { id: string; registration: UseFormRegisterReturn; error?: string };

export function DepartmentCheckboxList({ id, registration, error }: DepartmentCheckboxListProps) {
  const options = useDepartmentOptions();
  const errorId = `${id}-error`;
  return (
    <fieldset className="grid gap-2" aria-describedby={error ? errorId : undefined}>
      <legend className="mb-1 text-sm font-medium">Setores</legend>
      {options.isPending && <p role="status" className="text-sm text-muted-foreground">Carregando setores…</p>}
      {options.data?.map((option) => (
        <label key={option.id} className="flex items-center gap-2 text-sm">
          <input type="checkbox" value={option.id} name={registration.name} onChange={registration.onChange}
            onBlur={registration.onBlur} ref={registration.ref} className="size-4" />
          {option.establishmentName} · {option.name}
        </label>
      ))}
      <FieldMessage id={errorId} message={error} />
    </fieldset>
  );
}
