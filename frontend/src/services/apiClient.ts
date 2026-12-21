import { ApiError, type ProblemDetail } from "@/types/apiError";

type HttpMethod = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";

export type RequestOptions = {
  body?: unknown;
  headers?: Record<string, string>;
};

export type ApiResponse<T> = { data: T; headers: Headers };

const CSRF_COOKIE = "XSRF-TOKEN";
const CSRF_HEADER = "X-XSRF-TOKEN";
const NO_CONTENT = 204;
const SAFE_METHODS: ReadonlySet<HttpMethod> = new Set(["GET"]);

function readCookie(name: string): string | undefined {
  const entry = document.cookie.split("; ").find((cookie) => cookie.startsWith(`${name}=`));
  return entry ? decodeURIComponent(entry.slice(name.length + 1)) : undefined;
}

function buildHeaders(method: HttpMethod, options: RequestOptions): Headers {
  const headers = new Headers({ Accept: "application/json", ...options.headers });
  if (options.body !== undefined) headers.set("Content-Type", "application/json");
  const csrfToken = readCookie(CSRF_COOKIE);
  if (!SAFE_METHODS.has(method) && csrfToken) headers.set(CSRF_HEADER, csrfToken);
  return headers;
}

async function toApiError(response: Response): Promise<ApiError> {
  const isJson = response.headers.get("Content-Type")?.includes("json") ?? false;
  const problem: ProblemDetail = isJson ? ((await response.json()) as ProblemDetail) : {};
  return new ApiError(response.status, problem);
}

export async function request<T>(method: HttpMethod, path: string, options: RequestOptions = {}): Promise<ApiResponse<T>> {
  const response = await fetch(path, {
    method,
    credentials: "include",
    headers: buildHeaders(method, options),
    body: options.body === undefined ? undefined : JSON.stringify(options.body),
  });
  if (!response.ok) throw await toApiError(response);
  const data = response.status === NO_CONTENT ? undefined : await response.json();
  return { data: data as T, headers: response.headers };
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
