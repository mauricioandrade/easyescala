import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { getSubscription } from "@/services/subscriptionService";
import type { Subscription } from "@/types/admin";
import { SHARED_DATA_STALE_TIME_MS } from "@/utils/queryClient";

export const SUBSCRIPTION_KEY = ["subscription"] as const;

export function useSubscription(isEnabled: boolean): UseQueryResult<Subscription | null> {
  return useQuery({
    queryKey: SUBSCRIPTION_KEY,
    queryFn: getSubscription,
    enabled: isEnabled,
    staleTime: SHARED_DATA_STALE_TIME_MS,
  });
}
