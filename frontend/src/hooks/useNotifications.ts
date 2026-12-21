import { useMutation, useQuery, useQueryClient } from "@tanstack/react-query";
import type { UseMutationResult, UseQueryResult } from "@tanstack/react-query";
import { listUnreadNotifications, markNotificationRead } from "@/services/notificationService";
import type { AppNotification } from "@/types/admin";
import type { Page } from "@/types/page";

const UNREAD_KEY = ["notifications", "unread"] as const;
const REFRESH_INTERVAL_MS = 60_000;

export function useUnreadNotifications(): UseQueryResult<Page<AppNotification>> {
  return useQuery({ queryKey: UNREAD_KEY, queryFn: listUnreadNotifications, refetchInterval: REFRESH_INTERVAL_MS });
}

export function useMarkNotificationRead(): UseMutationResult<void, Error, string> {
  const queryClient = useQueryClient();
  return useMutation({
    mutationFn: markNotificationRead,
    onSuccess: () => void queryClient.invalidateQueries({ queryKey: UNREAD_KEY }),
  });
}
