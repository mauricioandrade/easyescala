import type { AssignmentPreview, PatternAssignment, PatternAssignmentInput } from "@/types/employeeSchedule";
import { apiGet, apiPost } from "./apiClient";

function assignmentsUrl(employeeId: string): string {
  return `/api/v1/employees/${encodeURIComponent(employeeId)}/pattern-assignments`;
}

export function listPatternAssignments(employeeId: string): Promise<PatternAssignment[]> {
  return apiGet<PatternAssignment[]>(assignmentsUrl(employeeId));
}

export function assignPattern(employeeId: string, input: PatternAssignmentInput): Promise<PatternAssignment> {
  return apiPost<PatternAssignment>(assignmentsUrl(employeeId), input);
}

export function previewAssignment(employeeId: string, input: PatternAssignmentInput): Promise<AssignmentPreview> {
  return apiPost<AssignmentPreview>(`${assignmentsUrl(employeeId)}/preview`, input);
}
