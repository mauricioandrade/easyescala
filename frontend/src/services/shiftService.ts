import type { Shift, ShiftInput } from "@/types/schedule";
import type { ArchiveStatus } from "@/types/structure";
import { withQuery } from "@/utils/queryString";
import { apiGet, apiPost, apiPut } from "./apiClient";

const SHIFTS_URL = "/api/v1/shifts";

function shiftUrl(id: string): string {
  return `${SHIFTS_URL}/${encodeURIComponent(id)}`;
}

export function listShifts(status: ArchiveStatus): Promise<Shift[]> {
  return apiGet<Shift[]>(withQuery(SHIFTS_URL, { status }));
}

export function createShift(input: ShiftInput): Promise<Shift> {
  return apiPost<Shift>(SHIFTS_URL, input);
}

export function updateShift(shift: Shift, input: ShiftInput): Promise<Shift> {
  return apiPut<Shift>(shiftUrl(shift.id), input, { ifMatch: `"${shift.version}"` });
}

export function archiveShift(id: string): Promise<Shift> {
  return apiPost<Shift>(`${shiftUrl(id)}/archive`);
}

export function reactivateShift(id: string): Promise<Shift> {
  return apiPost<Shift>(`${shiftUrl(id)}/reactivate`);
}
