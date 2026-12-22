import type { UseFormRegisterReturn } from "react-hook-form";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { useJobTitles } from "@/hooks/useEmployees";
import { FieldMessage } from "../FieldMessage";

type JobTitleFieldProps = { id: string; registration: UseFormRegisterReturn; error?: string };

export function JobTitleField({ id, registration, error }: JobTitleFieldProps) {
  const jobTitles = useJobTitles();
  const { name, onChange, onBlur, ref } = registration;
  const listId = `${id}-options`;
  const errorId = `${id}-error`;
  return (
    <div className="grid gap-1.5">
      <Label htmlFor={id}>Cargo</Label>
      <Input id={id} list={listId} autoComplete="off" aria-invalid={error ? true : undefined}
        aria-describedby={error ? errorId : undefined} name={name} onChange={onChange} onBlur={onBlur} ref={ref} />
      <datalist id={listId}>
        {jobTitles.data?.map((title) => <option key={title} value={title} />)}
      </datalist>
      <FieldMessage id={errorId} message={error} />
    </div>
  );
}
