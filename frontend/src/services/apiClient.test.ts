import { http, HttpResponse } from "msw";
import { describe, expect, it } from "vitest";
import { ApiError } from "@/types/apiError";
import { server } from "@/test/mocks/server";
import { apiDelete, apiGet, apiPatch, apiPost, apiPut, request, requestVersioned } from "./apiClient";

const ORDERS_URL = "/api/v1/things";

describe("apiClient", () => {
  it("should send the CSRF header when the method changes data", async () => {
    document.cookie = "XSRF-TOKEN=csrf-123; path=/";
    let receivedToken: string | null = null;
    server.use(
      http.post(`*${ORDERS_URL}`, ({ request: received }) => {
        receivedToken = received.headers.get("X-XSRF-TOKEN");
        return HttpResponse.json({ id: "1" }, { status: 201 });
      }),
    );

    await apiPost(ORDERS_URL, { name: "x" });

    expect(receivedToken).toBe("csrf-123");
  });

  it("should fetch the CSRF cookie first when the browser has none yet", async () => {
    document.cookie = "XSRF-TOKEN=; expires=Thu, 01 Jan 1970 00:00:00 GMT; path=/";
    let receivedToken: string | null = null;
    server.use(
      http.get("*/api/v1/auth/session", () => {
        document.cookie = "XSRF-TOKEN=fresh-456; path=/";
        return HttpResponse.json({ type: "unauthorized" }, { status: 401 });
      }),
      http.post(`*${ORDERS_URL}`, ({ request: received }) => {
        receivedToken = received.headers.get("X-XSRF-TOKEN");
        return HttpResponse.json({ id: "1" }, { status: 201 });
      }),
    );

    await apiPost(ORDERS_URL, { name: "x" });

    expect(receivedToken).toBe("fresh-456");
  });

  it("should not send the CSRF header when the method is GET", async () => {
    document.cookie = "XSRF-TOKEN=csrf-123; path=/";
    let receivedToken: string | null = "unset";
    server.use(
      http.get(`*${ORDERS_URL}`, ({ request: received }) => {
        receivedToken = received.headers.get("X-XSRF-TOKEN");
        return HttpResponse.json([]);
      }),
    );

    await apiGet(ORDERS_URL);

    expect(receivedToken).toBeNull();
  });

  it("should send the JSON body and return the parsed response", async () => {
    server.use(http.put(`*${ORDERS_URL}`, async ({ request: received }) => HttpResponse.json(await received.json())));

    const result = await apiPut<{ name: string }>(ORDERS_URL, { name: "echo" });

    expect(result).toEqual({ name: "echo" });
  });

  it("should convert a problem detail into an ApiError with its fields", async () => {
    server.use(
      http.patch(`*${ORDERS_URL}`, () =>
        HttpResponse.json(
          {
            type: "https://easyescala.com.br/problems/weak-password",
            title: "Senha fraca",
            status: 422,
            detail: "A senha precisa ter pelo menos 10 caracteres.",
            errors: [{ field: "password", message: "muito curta" }],
          },
          { status: 422, headers: { "Content-Type": "application/problem+json" } },
        ),
      ),
    );

    const error = await apiPatch(ORDERS_URL, {}).catch((caught: unknown) => caught);

    expect(error).toBeInstanceOf(ApiError);
    expect(error).toMatchObject({ status: 422, type: "weak-password", message: "A senha precisa ter pelo menos 10 caracteres." });
    expect((error as ApiError).fieldErrors).toEqual([{ field: "password", message: "muito curta" }]);
    expect((error as ApiError).hasType("weak-password")).toBe(true);
  });

  it("should throw an ApiError with the status when the error has no body", async () => {
    server.use(http.get(`*${ORDERS_URL}`, () => new HttpResponse(null, { status: 500 })));

    const error = await apiGet(ORDERS_URL).catch((caught: unknown) => caught);

    expect(error).toMatchObject({ status: 500, type: "about:blank" });
  });

  it("should resolve to undefined when the response has no content", async () => {
    server.use(http.delete(`*${ORDERS_URL}/1`, () => new HttpResponse(null, { status: 204 })));

    const result = await apiDelete(`${ORDERS_URL}/1`);

    expect(result).toBeUndefined();
  });

  it("should resolve to undefined when an accepted response has an empty body", async () => {
    server.use(http.post(`*${ORDERS_URL}`, () => new HttpResponse(null, { status: 202 })));

    const result = await apiPost(ORDERS_URL, { name: "x" });

    expect(result).toBeUndefined();
  });

  it("should expose response headers when using request directly", async () => {
    server.use(http.get(`*${ORDERS_URL}/1`, () => HttpResponse.json({ id: "1" }, { headers: { ETag: '"3"' } })));

    const response = await request<{ id: string }>("GET", `${ORDERS_URL}/1`);

    expect(response.headers.get("ETag")).toBe('"3"');
    expect(response.data).toEqual({ id: "1" });
  });

  it("should send If-Match and return the new ETag when the request is versioned", async () => {
    let ifMatch: string | null = null;
    server.use(http.put(`*${ORDERS_URL}/1`, ({ request: received }) => {
      ifMatch = received.headers.get("If-Match");
      return HttpResponse.json({ id: "1" }, { headers: { ETag: '"4"' } });
    }));

    const result = await requestVersioned<{ id: string }>("PUT", `${ORDERS_URL}/1`, { body: {}, ifMatch: '"3"' });

    expect(ifMatch).toBe('"3"');
    expect(result).toEqual({ data: { id: "1" }, etag: '"4"' });
  });

  it("should reject with the status when the version is stale", async () => {
    server.use(http.put(`*${ORDERS_URL}/1`, () => HttpResponse.json({ type: "stale-version" }, { status: 412 })));

    const update = requestVersioned("PUT", `${ORDERS_URL}/1`, { body: {}, ifMatch: '"1"' });

    await expect(update).rejects.toMatchObject({ status: 412 });
  });
});
