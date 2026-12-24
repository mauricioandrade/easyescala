import type { Holiday, HolidayInput } from "@/types/schedule";
import { withQuery } from "@/utils/queryString";
import { apiDelete, apiGet, apiPost } from "./apiClient";

const HOLIDAYS_URL = "/api/v1/holidays";

export function listHolidays(establishmentId: string, year: number): Promise<Holiday[]> {
  return apiGet<Holiday[]>(withQuery(HOLIDAYS_URL, { establishmentId, year }));
}

export function createHoliday(input: HolidayInput): Promise<Holiday> {
  return apiPost<Holiday>(HOLIDAYS_URL, input);
}

export function deleteHoliday(id: string): Promise<void> {
  return apiDelete(`${HOLIDAYS_URL}/${encodeURIComponent(id)}`);
}
