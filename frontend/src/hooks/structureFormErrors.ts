import type { FieldValues, Path, UseFormSetError } from "react-hook-form";
import { errorMessage, messageForType } from "@/utils/apiErrors";
import { applyValidationErrors, hasValidationErrors } from "@/utils/fieldErrors";
import { applyServerFieldErrors } from "@/utils/formErrors";

export function showStructureErrors<T extends FieldValues & { name: string }>(
  error: Error,
  setError: UseFormSetError<T>,
  config: { nameTakenType: string; fields: readonly Path<T>[] },
): void {
  const nameRule = { type: config.nameTakenType, field: "name" as Path<T> };
  if (!applyServerFieldErrors(error, setError, [nameRule])) {
    applyValidationErrors(error, setError, config.fields);
  }
}

export function structureServerError(
  error: Error | null,
  config: { nameTakenType: string; fields: readonly string[] },
): string | undefined {
  if (!error) return undefined;
  const isFieldProblem = messageForType(error, config.nameTakenType) || hasValidationErrors(error, config.fields);
  return isFieldProblem ? undefined : errorMessage(error);
}
