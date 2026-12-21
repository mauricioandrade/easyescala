import { request as playwrightRequest, type APIRequestContext } from "@playwright/test";
import { PLATFORM_ADMIN_STATE } from "./env";
import { linkFromLatestEmail } from "./mailpit";
import { STRONG_PASSWORD, uniqueCnpj, uniqueEmail } from "./uniqueData";

const CSRF_COOKIE = "XSRF-TOKEN";
const CSRF_HEADER = "X-XSRF-TOKEN";
const NO_SESSION = { cookies: [], origins: [] };

async function csrfHeaders(context: APIRequestContext): Promise<Record<string, string>> {
  await context.get("/api/v1/auth/session");
  const { cookies } = await context.storageState();
  const token = cookies.find((cookie) => cookie.name === CSRF_COOKIE)?.value;
  return token ? { [CSRF_HEADER]: token } : {};
}

async function postJson(context: APIRequestContext, path: string, data: unknown): Promise<void> {
  const response = await context.post(path, { data, headers: await csrfHeaders(context) });
  if (!response.ok()) throw new Error(`POST ${path} failed with ${response.status()}`);
}

async function createCompany(baseURL: string, adminEmail: string): Promise<void> {
  const platform = await playwrightRequest.newContext({ baseURL, storageState: PLATFORM_ADMIN_STATE });
  await postJson(platform, "/api/v1/platform/companies", {
    cnpj: uniqueCnpj(), legalName: "Empresa E2E Ltda", state: "PE", city: "Recife", plan: "Básico",
    maxActiveEmployees: 10, trialDays: 30, admin: { name: "Admin E2E", email: adminEmail },
  });
  await platform.dispose();
}

async function acceptInvitation(baseURL: string, invitationPath: string): Promise<void> {
  const visitor = await playwrightRequest.newContext({ baseURL, storageState: NO_SESSION });
  const token = invitationPath.split("/").at(-1);
  const preview = await (await visitor.get(`/api/v1/public/invitations/${token}`)).json();
  await postJson(visitor, `/api/v1/public/invitations/${token}/accept`, {
    password: STRONG_PASSWORD,
    acceptTerms: true,
    termsVersion: preview.termsVersion,
    privacyVersion: preview.privacyVersion,
  });
  await visitor.dispose();
}

export async function createCompanyAdmin(baseURL: string, mail: APIRequestContext): Promise<string> {
  const email = uniqueEmail("admin");
  await createCompany(baseURL, email);
  await acceptInvitation(baseURL, await linkFromLatestEmail(mail, email, "/convite/"));
  return email;
}
