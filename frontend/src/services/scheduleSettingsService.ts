import type { ScheduleSettings } from "@/types/schedule";
import { requestVersioned, type Versioned } from "./apiClient";

const SETTINGS_URL = "/api/v1/schedule-settings";

export function getScheduleSettings(): Promise<Versioned<ScheduleSettings>> {
  return requestVersioned<ScheduleSettings>("GET", SETTINGS_URL);
}

export function saveScheduleSettings(settings: ScheduleSettings, etag: string): Promise<Versioned<ScheduleSettings>> {
  return requestVersioned<ScheduleSettings>("PUT", SETTINGS_URL, { body: settings, ifMatch: etag });
}
