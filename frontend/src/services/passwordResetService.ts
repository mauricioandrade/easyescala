import { apiGet, apiPost } from "./apiClient";

const RESETS_URL = "/api/v1/public/password-resets";

export async function requestPasswordReset(email: string): Promise<void> {
  await apiPost<undefined>(RESETS_URL, { email });
}

export async function validateResetToken(token: string): Promise<void> {
  await apiGet<undefined>(`${RESETS_URL}/${encodeURIComponent(token)}`);
}

export async function resetPassword(token: string, newPassword: string): Promise<void> {
  await apiPost<undefined>(`${RESETS_URL}/${encodeURIComponent(token)}`, { newPassword });
}
