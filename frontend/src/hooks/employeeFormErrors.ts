import type { FieldValues, Path, UseFormSetError } from "react-hook-form";
import { ApiError } from "@/types/apiError";
import { errorMessage, messageForType } from "@/utils/apiErrors";
import { EMPLOYEE_FIELDS } from "@/utils/employeeRules";
import { applyValidationErrors, hasValidationErrors } from "@/utils/fieldErrors";
import { applyServerFieldErrors } from "@/utils/formErrors";

const DISMISSED_CPF = "cpf-belongs-to-dismissed-employee";

const SERVER_RULES = [
  { type: "cpf-already-registered", field: "cpf" },
  { type: DISMISSED_CPF, field: "cpf" },
  { type: "email-in-use", field: "email" },
  { type: "invalid-admission-date", field: "admissionDate" },
] as const;

export function showEmployeeErrors<T extends FieldValues>(error: Error, setError: UseFormSetError<T>): void {
  const rules = SERVER_RULES.map((rule) => ({ type: rule.type, field: rule.field as Path<T> }));
  if (!applyServerFieldErrors(error, setError, rules)) {
    applyValidationErrors(error, setError, EMPLOYEE_FIELDS.map((field) => field as Path<T>));
  }
}

export function employeeServerError(error: Error | null): string | undefined {
  if (!error) return undefined;
  const isFieldProblem = SERVER_RULES.some((rule) => messageForType(error, rule.type))
    || hasValidationErrors(error, EMPLOYEE_FIELDS);
  return isFieldProblem ? undefined : errorMessage(error);
}

export function dismissedEmployeeId(error: Error | null): string | undefined {
  if (!(error instanceof ApiError) || !error.hasType(DISMISSED_CPF)) return undefined;
  const id = error.properties.employeeId;
  return typeof id === "string" ? id : undefined;
}
