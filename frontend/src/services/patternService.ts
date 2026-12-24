import type { PatternTemplate, SchedulePattern, SchedulePatternInput } from "@/types/schedule";
import type { ArchiveStatus } from "@/types/structure";
import { withQuery } from "@/utils/queryString";
import { apiGet, apiPost, apiPut } from "./apiClient";

const PATTERNS_URL = "/api/v1/schedule-patterns";

function patternUrl(id: string): string {
  return `${PATTERNS_URL}/${encodeURIComponent(id)}`;
}

export function listPatterns(status: ArchiveStatus): Promise<SchedulePattern[]> {
  return apiGet<SchedulePattern[]>(withQuery(PATTERNS_URL, { status }));
}

export function listPatternTemplates(): Promise<PatternTemplate[]> {
  return apiGet<PatternTemplate[]>(`${PATTERNS_URL}/templates`);
}

export function createPattern(input: SchedulePatternInput): Promise<SchedulePattern> {
  return apiPost<SchedulePattern>(PATTERNS_URL, input);
}

export function updatePattern(pattern: SchedulePattern, input: SchedulePatternInput): Promise<SchedulePattern> {
  return apiPut<SchedulePattern>(patternUrl(pattern.id), input, { ifMatch: `"${pattern.version}"` });
}

export function archivePattern(id: string): Promise<SchedulePattern> {
  return apiPost<SchedulePattern>(`${patternUrl(id)}/archive`);
}

export function reactivatePattern(id: string): Promise<SchedulePattern> {
  return apiPost<SchedulePattern>(`${patternUrl(id)}/reactivate`);
}
