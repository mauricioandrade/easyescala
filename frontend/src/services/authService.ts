import type { components } from "@/types/api";
import { ApiError } from "@/types/apiError";
import type { Session } from "@/types/session";
import { apiGet, apiPost, apiPut } from "./apiClient";

export type LoginRequest = components["schemas"]["LoginRequestV1"];
export type ChangePasswordRequest = components["schemas"]["ChangePasswordRequestV1"];

const AUTH_URL = "/api/v1/auth";
const UNAUTHORIZED = 401;

export async function getSession(): Promise<Session | null> {
  try {
    return await apiGet<Session>(`${AUTH_URL}/session`);
  } catch (error) {
    if (error instanceof ApiError && error.status === UNAUTHORIZED) return null;
    throw error;
  }
}

export function login(request: LoginRequest): Promise<Session> {
  return apiPost<Session>(`${AUTH_URL}/login`, request);
}

export async function logout(): Promise<void> {
  await apiPost<undefined>(`${AUTH_URL}/logout`);
}

export function switchCompany(companyId: string): Promise<Session> {
  return apiPut<Session>(`${AUTH_URL}/active-company`, { companyId });
}

export async function changePassword(request: ChangePasswordRequest): Promise<void> {
  await apiPut<undefined>(`${AUTH_URL}/password`, request);
}
