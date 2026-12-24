import type { DayChange, ScheduleGrid, ScheduleRef } from "@/types/scheduleGrid";
import { requestVersioned, type Versioned } from "./apiClient";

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
