import type { FieldValues, Path, UseFormSetError } from "react-hook-form";
import { messageForType } from "./apiErrors";

export type ServerFieldRule<T extends FieldValues> = { type: string; field: Path<T> };

export function applyServerFieldErrors<T extends FieldValues>(
  error: unknown,
  setError: UseFormSetError<T>,
  rules: ServerFieldRule<T>[],
): boolean {
  const rule = rules.find((candidate) => messageForType(error, candidate.type));
  if (!rule) return false;
  setError(rule.field, { type: "server", message: messageForType(error, rule.type) }, { shouldFocus: true });
  return true;
}
