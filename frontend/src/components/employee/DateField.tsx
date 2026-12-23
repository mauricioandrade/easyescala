import type { UseFormRegisterReturn } from "react-hook-form";
import { TextField } from "../TextField";

type DateFieldProps = { id: string; label: string; registration: UseFormRegisterReturn; error?: string };

export function DateField({ id, label, registration, error }: DateFieldProps) {
  return <TextField id={id} type="date" label={label} registration={registration} error={error} />;
}
