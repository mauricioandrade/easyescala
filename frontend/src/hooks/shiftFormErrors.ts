import type { UseFormSetError } from "react-hook-form";
import { errorMessage, messageForType } from "@/utils/apiErrors";
import { applyValidationErrors, hasValidationErrors } from "@/utils/fieldErrors";
import { applyServerFieldErrors } from "@/utils/formErrors";
import { SHIFT_FIELDS, type ShiftValues } from "@/utils/shiftRules";

const CODE_TAKEN = "shift-code-taken";

export function showShiftErrors(error: Error, setError: UseFormSetError<ShiftValues>): void {
  if (!applyServerFieldErrors(error, setError, [{ type: CODE_TAKEN, field: "code" }])) {
    applyValidationErrors(error, setError, SHIFT_FIELDS);
  }
}

export function shiftServerError(error: Error | null): string | undefined {
  if (!error) return undefined;
  const isFieldProblem = messageForType(error, CODE_TAKEN) || hasValidationErrors(error, SHIFT_FIELDS);
  return isFieldProblem ? undefined : errorMessage(error);
}
