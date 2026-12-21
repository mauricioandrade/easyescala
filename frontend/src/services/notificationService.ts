import type { AppNotification } from "@/types/admin";
import type { Page } from "@/types/page";
import { withQuery } from "@/utils/queryString";
import { apiGet, apiPost } from "./apiClient";

const NOTIFICATIONS_URL = "/api/v1/notifications";
const PAGE_SIZE = 10;

export function listUnreadNotifications(): Promise<Page<AppNotification>> {
  return apiGet<Page<AppNotification>>(withQuery(NOTIFICATIONS_URL, { unread: true, size: PAGE_SIZE }));
}

export async function markNotificationRead(id: string): Promise<void> {
  await apiPost<undefined>(`${NOTIFICATIONS_URL}/${encodeURIComponent(id)}/read`);
}
