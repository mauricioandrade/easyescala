import type { Page } from "@/types/page";
import type { ArchiveStatus, Establishment, EstablishmentInput } from "@/types/structure";
import { withQuery } from "@/utils/queryString";
import { apiGet, apiPost, apiPut } from "./apiClient";

const ESTABLISHMENTS_URL = "/api/v1/establishments";

function establishmentUrl(id: string): string {
  return `${ESTABLISHMENTS_URL}/${encodeURIComponent(id)}`;
}

export function listEstablishments(
  status: ArchiveStatus, page: number, size?: number,
): Promise<Page<Establishment>> {
  return apiGet<Page<Establishment>>(withQuery(ESTABLISHMENTS_URL, { status, page, size }));
}

export function createEstablishment(input: EstablishmentInput): Promise<Establishment> {
  return apiPost<Establishment>(ESTABLISHMENTS_URL, input);
}

export function updateEstablishment(id: string, input: EstablishmentInput): Promise<Establishment> {
  return apiPut<Establishment>(establishmentUrl(id), input);
}

export function archiveEstablishment(id: string): Promise<Establishment> {
  return apiPost<Establishment>(`${establishmentUrl(id)}/archive`);
}

export function reactivateEstablishment(id: string): Promise<Establishment> {
  return apiPost<Establishment>(`${establishmentUrl(id)}/reactivate`);
}
