import type { Subscription } from "@/types/admin";
import { isNotFound } from "@/utils/apiErrors";
import { apiGet } from "./apiClient";

const SUBSCRIPTION_URL = "/api/v1/subscription";

export async function getSubscription(): Promise<Subscription | null> {
  try {
    return await apiGet<Subscription>(SUBSCRIPTION_URL);
  } catch (error) {
    if (isNotFound(error)) return null;
    throw error;
  }
}
