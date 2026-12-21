import type { SubscriptionStatus } from "@/types/admin";
import { statusInfo } from "./statusLabels";

export const SUBSCRIPTION_STATUSES: readonly SubscriptionStatus[] =
  ["TRIAL", "ACTIVE", "PAST_DUE", "SUSPENDED", "CANCELLED"];

export const STATUS_OPTIONS = SUBSCRIPTION_STATUSES.map((status) => ({
  value: status,
  label: statusInfo(status).label,
}));

export const STATUS_FILTER_OPTIONS = [{ value: "", label: "Todas" }, ...STATUS_OPTIONS];
