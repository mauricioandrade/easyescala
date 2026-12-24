import { ApiError } from "@/types/apiError";
import type { Violation } from "@/types/scheduleGrid";

/** The problems that made the server refuse a change or a publication. */
export function refusedViolations(error: unknown): Violation[] {
  const violations = error instanceof ApiError ? error.properties.violations : undefined;
  return Array.isArray(violations) ? (violations as Violation[]) : [];
}
