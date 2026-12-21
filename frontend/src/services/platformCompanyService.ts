import type { components } from "@/types/api";
import type { Page } from "@/types/page";
import type {
  AdminInvitationInfo, CompanyDetail, CompanyFilter, CompanySummary, SubscriptionChange, VersionedCompany,
} from "@/types/platform";
import { withQuery } from "@/utils/queryString";
import { apiGet, apiPost, request } from "./apiClient";

export type CreateCompanyRequest = components["schemas"]["CreateCompanyRequestV1"];
export type UpdateSubscriptionRequest = components["schemas"]["UpdateSubscriptionRequestV1"];

const COMPANIES_URL = "/api/v1/platform/companies";

function companyUrl(id: string): string {
  return `${COMPANIES_URL}/${encodeURIComponent(id)}`;
}

export function listCompanies(filter: CompanyFilter): Promise<Page<CompanySummary>> {
  return apiGet<Page<CompanySummary>>(withQuery(COMPANIES_URL, filter));
}

export function createCompany(company: CreateCompanyRequest): Promise<CompanyDetail> {
  return apiPost<CompanyDetail>(COMPANIES_URL, company);
}

export async function getCompany(id: string): Promise<VersionedCompany> {
  const response = await request<CompanyDetail>("GET", companyUrl(id));
  return { company: response.data, etag: response.headers.get("ETag") };
}

export async function updateSubscription(
  id: string,
  change: { etag: string; body: UpdateSubscriptionRequest },
): Promise<VersionedCompany> {
  const response = await request<CompanyDetail>("PATCH", `${companyUrl(id)}/subscription`, {
    body: change.body,
    headers: { "If-Match": change.etag },
  });
  return { company: response.data, etag: response.headers.get("ETag") };
}

export function listSubscriptionHistory(id: string, page: number): Promise<Page<SubscriptionChange>> {
  return apiGet<Page<SubscriptionChange>>(withQuery(`${companyUrl(id)}/subscription-history`, { page }));
}

export function resendAdminInvitation(id: string): Promise<AdminInvitationInfo> {
  return apiPost<AdminInvitationInfo>(`${companyUrl(id)}/admin-invitation/resend`);
}
