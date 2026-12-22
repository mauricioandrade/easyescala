import { ApiError, type ProblemDetail } from "@/types/apiError";

type HttpMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";

export type RequestOptions = {
  body?: unknown;
  headers?: Record<string, string>;
  ifMatch?: string;
};

export type ApiResponse<T> = { data: T; headers: Headers };

export type Versioned<T> = { data: T; etag: string | null };

const CSRF_COOKIE = "XSRF-TOKEN";
const CSRF_HEADER = "X-XSRF-TOKEN";
const SAFE_METHODS: ReadonlySet<HttpMethod> = new Set(["GET"]);
const CSRF_SOURCE_PATH = "/api/v1/auth/session";

function readCookie(name: string): string | undefined {
  const entry = document.cookie.split("; ").find((cookie) => cookie.startsWith(`${name}=`));
  return entry ? decodeURIComponent(entry.slice(name.length + 1)) : undefined;
}

async function csrfToken(): Promise<string | undefined> {
  const current = readCookie(CSRF_COOKIE);
  if (current) return current;
  await fetch(CSRF_SOURCE_PATH, { credentials: "include", headers: { Accept: "application/json" } });
  return readCookie(CSRF_COOKIE);
}

async function buildHeaders(method: HttpMethod, options: RequestOptions): Promise<Headers> {
  const headers = new Headers({ Accept: "application/json", ...options.headers });
  if (options.body !== undefined) headers.set("Content-Type", "application/json");
  if (options.ifMatch !== undefined) headers.set("If-Match", options.ifMatch);
  if (SAFE_METHODS.has(method)) return headers;
  const token = await csrfToken();
  if (token) headers.set(CSRF_HEADER, token);
  return headers;
}

async function toApiError(response: Response): Promise<ApiError> {
  const isJson = response.headers.get("Content-Type")?.includes("json") ?? false;
  const problem: ProblemDetail = isJson ? ((await response.json()) as ProblemDetail) : {};
  return new ApiError(response.status, problem);
}

export async function request<T>(
  method: HttpMethod,
  path: string,
  options: RequestOptions = {},
): Promise<ApiResponse<T>> {
  const response = await fetch(path, {
    method,
    credentials: "include",
    headers: await buildHeaders(method, options),
    body: options.body === undefined ? undefined : JSON.stringify(options.body),
  });
  if (!response.ok) throw await toApiError(response);
  const text = await response.text();
  const data: unknown = text === "" ? undefined : JSON.parse(text);
  return { data: data as T, headers: response.headers };
}

export async function requestVersioned<T>(
  method: HttpMethod,
  path: string,
  options: RequestOptions = {},
): Promise<Versioned<T>> {
  const response = await request<T>(method, path, options);
  return { data: response.data, etag: response.headers.get("ETag") };
}

export async function apiGet<T>(path: string, options?: RequestOptions): Promise<T> {
  return (await request<T>("GET", path, options)).data;
}

export async function apiPost<T>(path: string, body?: unknown, options?: RequestOptions): Promise<T> {
  return (await request<T>("POST", path, { ...options, body })).data;
}

export async function apiPut<T>(path: string, body?: unknown, options?: RequestOptions): Promise<T> {
  return (await request<T>("PUT", path, { ...options, body })).data;
}

export async function apiPatch<T>(path: string, body?: unknown, options?: RequestOptions): Promise<T> {
  return (await request<T>("PATCH", path, { ...options, body })).data;
}

export async function apiDelete(path: string, options?: RequestOptions): Promise<void> {
  await request<undefined>("DELETE", path, options);
}
