import type { MyEmployee } from "@/types/me";
import { isNotFound } from "@/utils/apiErrors";
import { apiGet } from "./apiClient";

const MY_EMPLOYEE_URL = "/api/v1/me/employee";

export async function getMyEmployee(): Promise<MyEmployee | null> {
  try {
    return await apiGet<MyEmployee>(MY_EMPLOYEE_URL);
  } catch (error) {
    if (isNotFound(error)) return null;
    throw error;
  }
}
