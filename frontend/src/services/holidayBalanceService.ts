import type { HolidayBalance, HolidayOpening } from "@/types/employeeSchedule";
import { apiGet, apiPut } from "./apiClient";

function balanceUrl(employeeId: string): string {
  return `/api/v1/employees/${encodeURIComponent(employeeId)}/holiday-balance`;
}

export function getHolidayBalance(employeeId: string): Promise<HolidayBalance> {
  return apiGet<HolidayBalance>(balanceUrl(employeeId));
}

export function saveHolidayOpening(employeeId: string, opening: HolidayOpening): Promise<HolidayBalance> {
  return apiPut<HolidayBalance>(`${balanceUrl(employeeId)}/opening`, opening);
}
