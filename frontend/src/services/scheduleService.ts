import type { DayChange, HolidayQueue, ScheduleGrid, ScheduleRef } from "@/types/scheduleGrid";
import { withQuery } from "@/utils/queryString";
import { apiGet, requestVersioned, type Versioned } from "./apiClient";

function scheduleUrl({ departmentId, month }: ScheduleRef): string {
  return `/api/v1/schedules/${encodeURIComponent(departmentId)}/${encodeURIComponent(month)}`;
}

export function getSchedule(ref: ScheduleRef): Promise<Versioned<ScheduleGrid>> {
  return requestVersioned<ScheduleGrid>("GET", scheduleUrl(ref));
}

export function generateSchedule(ref: ScheduleRef): Promise<Versioned<ScheduleGrid>> {
  return requestVersioned<ScheduleGrid>("POST", `${scheduleUrl(ref)}/generate`);
}

export function editDays(ref: ScheduleRef, changes: DayChange[], etag: string): Promise<Versioned<ScheduleGrid>> {
  return requestVersioned<ScheduleGrid>("PATCH", `${scheduleUrl(ref)}/days`, { body: { changes }, ifMatch: etag });
}

export function regenerateSchedule(
  ref: ScheduleRef, employeeIds: string[], etag: string,
): Promise<Versioned<ScheduleGrid>> {
  return requestVersioned<ScheduleGrid>("POST", `${scheduleUrl(ref)}/regenerate`,
    { body: { employeeIds }, ifMatch: etag });
}

export function publishSchedule(
  ref: ScheduleRef, acknowledged: string[], etag: string,
): Promise<Versioned<ScheduleGrid>> {
  return requestVersioned<ScheduleGrid>("POST", `${scheduleUrl(ref)}/publish`,
    { body: { acknowledged }, ifMatch: etag });
}

export function getHolidayQueue(ref: ScheduleRef, date: string): Promise<HolidayQueue> {
  return apiGet<HolidayQueue>(withQuery(`${scheduleUrl(ref)}/holiday-queue`, { date }));
}
