import type { KnownWarning, KnownWarningInput } from "@/types/scheduleGrid";
import { withQuery } from "@/utils/queryString";
import { apiDelete, apiGet, apiPost } from "./apiClient";

const KNOWN_WARNINGS_URL = "/api/v1/known-warnings";

export function listKnownWarnings(departmentId: string): Promise<KnownWarning[]> {
  return apiGet<KnownWarning[]>(withQuery(KNOWN_WARNINGS_URL, { departmentId }));
}

export function createKnownWarning(input: KnownWarningInput): Promise<{ id: string }> {
  return apiPost<{ id: string }>(KNOWN_WARNINGS_URL, input);
}

export function revokeKnownWarning(id: string): Promise<void> {
  return apiDelete(`${KNOWN_WARNINGS_URL}/${encodeURIComponent(id)}`);
}
