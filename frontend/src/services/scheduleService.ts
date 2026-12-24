import type { ScheduleGrid, ScheduleRef } from "@/types/scheduleGrid";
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
