import { useSearchParams } from "react-router";
import type { SubscriptionStatus } from "@/types/admin";
import type { CompanyFilter } from "@/types/platform";
import { SUBSCRIPTION_STATUSES } from "@/utils/subscriptionOptions";



function parseStatus(value: string | null): SubscriptionStatus | undefined {
  return SUBSCRIPTION_STATUSES.find((status) => status === value);
}

type CompanyFilters = {
  filter: CompanyFilter;
  hasFilter: boolean;
  apply: (changes: { status?: string; q?: string }) => void;
  goToPage: (page: number) => void;
};

export function useCompanyFilters(): CompanyFilters {
  const [params, setParams] = useSearchParams();
  const filter: CompanyFilter = {
    status: parseStatus(params.get("status")),
    q: params.get("q") ?? undefined,
    page: Number(params.get("page") ?? 0),
  };
  const apply = (changes: { status?: string; q?: string }) => {
    const next = new URLSearchParams();
    if (changes.status) next.set("status", changes.status);
    if (changes.q?.trim()) next.set("q", changes.q.trim());
    setParams(next);
  };
  const goToPage = (page: number) => {
    const next = new URLSearchParams(params);
    next.set("page", String(page));
    setParams(next);
  };
  return { filter, hasFilter: filter.status !== undefined || filter.q !== undefined, apply, goToPage };
}
