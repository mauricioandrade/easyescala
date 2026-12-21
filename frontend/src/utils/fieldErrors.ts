import type { FieldValues, Path, UseFormSetError } from "react-hook-form";
import { ApiError } from "@/types/apiError";

function knownErrors(error: unknown, fields: readonly string[]) {
  if (!(error instanceof ApiError)) return [];
  return error.fieldErrors.filter((fieldError) => fields.includes(fieldError.field));
}

export function hasValidationErrors(error: unknown, fields: readonly string[]): boolean {
  return knownErrors(error, fields).length > 0;
}

export function applyValidationErrors<T extends FieldValues>(
  error: unknown,
  setError: UseFormSetError<T>,
  fields: readonly Path<T>[],
): void {
  knownErrors(error, fields).forEach((fieldError, index) => {
    const field = fields.find((candidate) => candidate === fieldError.field);
    if (field) setError(field, { type: "server", message: fieldError.message }, { shouldFocus: index === 0 });
  });
}
