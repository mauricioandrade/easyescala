import { useQuery, type UseQueryResult } from "@tanstack/react-query";
import { getSubscription } from "@/services/subscriptionService";
import type { Subscription } from "@/types/admin";

export function useSubscription(isEnabled: boolean): UseQueryResult<Subscription | null> {
  return useQuery({ queryKey: ["subscription"], queryFn: getSubscription, enabled: isEnabled });
}
