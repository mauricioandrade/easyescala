import { HttpResponse } from "msw";

export function problem(status: number, type: string, detail: string): HttpResponse<string> {
  return new HttpResponse(
    JSON.stringify({ type: `https://easyescala.com.br/problems/${type}`, status, detail }),
    { status, headers: { "Content-Type": "application/problem+json" } },
  );
}
