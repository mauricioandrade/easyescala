import { http, HttpResponse, type JsonBodyType } from "msw";
import { server } from "./server";

export type CapturedRequest = { url: URL; body: unknown; ifMatch: string | null };

type Method = "get" | "post" | "put" | "patch" | "delete";

export function captureRequests(method: Method, path: string, response: JsonBodyType = {}): CapturedRequest[] {
  const calls: CapturedRequest[] = [];
  server.use(http[method](path, async ({ request }) => {
    const text = await request.text();
    calls.push({
      url: new URL(request.url), body: text ? JSON.parse(text) : undefined, ifMatch: request.headers.get("If-Match"),
    });
    return HttpResponse.json(response);
  }));
  return calls;
}
