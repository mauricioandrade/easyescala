# Frontend and E2E Testing Rules

Follow these rules whenever you write or change frontend code or E2E tests. They extend `tests.md` (coverage, FIRST, AAA, one concept per test, test pyramid): everything there still applies. Also follow the `react-frontend` skill and `javascript-typescript.md`.
All code, names and identifiers are in English. Lines starting with *PT:* are short Portuguese notes for the human reader; never write Portuguese comments in code.

## 1. Tools
| What | Tool |
|---|---|
| Unit and component tests | Vitest + React Testing Library + `@testing-library/user-event` + `@testing-library/jest-dom` |
| HTTP mocking | MSW (Mock Service Worker) |
| Coverage | Vitest coverage (`v8`), minimum 80% of lines |
| E2E | Playwright (TypeScript), in `e2e/` at the repository root |

*PT: Vitest roda os testes, Testing Library renderiza e interage como o usuário, MSW finge ser o backend e Playwright faz o E2E no navegador.*

## 2. What to test in each folder
| Folder | What to test | How |
|---|---|---|
| `utils/` | every function, including edge cases | plain Vitest, no render |
| `services/` | URL, method, body, success and error responses | MSW |
| `hooks/` | state and data logic: loading, success, error | `renderHook` + MSW |
| `components/` | what the user sees and can do | `render` + `userEvent` |
| `views/` | screen states: loading, success, empty, error | `render` with providers + MSW |
| `types/`, `assets/` | nothing | - |

*PT: função pura testa direto; service e hook com o backend falso (MSW); componente e tela testam o que aparece e o que o usuário faz. Toda tela testa os estados: carregando, sucesso, vazio e erro.*

## 3. Test behavior, the way the user does
Test what the user sees and does. Never test implementation details: internal state, private functions, CSS classes, how many times a component rendered.
- Query priority: `getByRole` → `getByLabelText` → `getByPlaceholderText` → `getByText` → `getByTestId` (last resort).
- If an element cannot be found by role or label, fix the component (it is an accessibility bug). Do not switch to `getByTestId`.
- Use `userEvent`, never `fireEvent`.

*PT: teste o que o usuário vê e faz, não o funcionamento interno. Procure elementos pelo papel (`button`, `textbox`) e pelo label. Não achou? O componente está inacessível: conserte ele, não o teste.*
```tsx
// Bad: implementation details
expect(container.querySelector(".btn-primary")).toBeTruthy();
fireEvent.click(screen.getByTestId("submit"));

// Good
await userEvent.click(screen.getByRole("button", { name: "Place order" }));
expect(screen.getByRole("status")).toHaveTextContent("Order placed");
```

## 4. Structure and naming
One `describe` per unit under test. Name tests `it("should <expected result> when <condition>")`. Use Arrange / Act / Assert separated by one blank line, no comments (as in `tests.md`).
*PT: um `describe` por componente/hook/função e o nome do teste no formato "should ... when ...". Estrutura AAA igual ao backend.*
```tsx
describe("SignUpForm", () => {
  it("should show an error when the email is invalid", async () => {
    render(<SignUpForm />);

    await userEvent.type(screen.getByLabelText("Email"), "invalid");
    await userEvent.click(screen.getByRole("button", { name: "Sign up" }));

    expect(screen.getByText("Invalid email")).toBeVisible();
  });
});
```

## 5. Async: findBy, never fixed waits
For content that appears later, use `findBy*` or `waitFor`. Never use `setTimeout` or sleeps. Never put actions inside `waitFor`, only assertions. Use `queryBy*` only to assert that something is absent.
*PT: o que aparece depois (resposta da API) se espera com `findBy`. Nada de "esperar 2 segundos". `queryBy` só para conferir que algo NÃO está na tela.*
```tsx
// Bad
await new Promise((resolve) => setTimeout(resolve, 1000));
expect(screen.getByText("3 orders")).toBeInTheDocument();

// Good
expect(await screen.findByText("3 orders")).toBeVisible();
expect(screen.queryByRole("progressbar")).not.toBeInTheDocument();
```

## 6. Mock HTTP with MSW, never fetch
Never mock `fetch`, `axios` or service modules by hand. Default handlers live in `src/test/mocks/handlers.ts`. Override them per test with `server.use(...)`. Unhandled requests fail the test.
*PT: o backend falso é o MSW. As respostas padrão ficam em `handlers.ts`; um teste que precisa de erro ou lista vazia troca só aquela resposta com `server.use`. Requisição sem resposta definida derruba o teste.*
```ts
// src/test/mocks/handlers.ts
import { http, HttpResponse } from "msw";

export const handlers = [
  http.get("*/api/orders", () => HttpResponse.json([{ id: "1", total: 120 }])),
];

// src/test/mocks/server.ts
import { setupServer } from "msw/node";
import { handlers } from "./handlers";

export const server = setupServer(...handlers);
```
```tsx
describe("OrderList", () => {
  it("should list the orders when the request succeeds", async () => {
    render(<OrderList />);

    const items = await screen.findAllByRole("listitem");

    expect(items).toHaveLength(1);
  });

  it("should show an error message when the request fails", async () => {
    server.use(http.get("*/api/orders", () => new HttpResponse(null, { status: 500 })));

    render(<OrderList />);

    expect(await screen.findByRole("alert")).toHaveTextContent("Could not load orders");
  });
});
```

## 7. Hooks
Test custom hooks with `renderHook`. Assert the returned values, not the internal state.
*PT: hook se testa com `renderHook`, conferindo o que ele devolve.*
```ts
it("should return the orders when the service responds", async () => {
  const { result } = renderHook(() => useOrders());

  await waitFor(() => expect(result.current.orders).toHaveLength(1));
});
```

## 8. Repeatable: time, randomness and storage
- Dates: `vi.useFakeTimers({ toFake: ["Date"] })` and `vi.setSystemTime(...)`; restore with `vi.useRealTimers()`.
- Randomness: stub `Math.random` or `crypto.randomUUID` when the output depends on them.
- Mocks, `localStorage` and handlers are reset between tests (see the setup below).

*PT: data fixa com fake timers (só o `Date`, para não travar o `userEvent`), aleatório substituído e tudo limpo entre um teste e outro.*
```ts
beforeEach(() => {
  vi.useFakeTimers({ toFake: ["Date"] });
  vi.setSystemTime(new Date("2026-12-25T10:00:00Z"));
});

afterEach(() => vi.useRealTimers());
```

## 9. No component snapshots
Do not use snapshot tests for components. Assert the specific text, role or state that matters.
*PT: nada de snapshot de componente: confira exatamente o que importa na tela.*

## 10. E2E with Playwright
- Only critical user flows (login, checkout, sign-up). Edge cases belong in unit tests.
- Locators: `getByRole`, `getByLabel`, `getByText`. Never CSS or XPath selectors tied to layout.
- Web-first assertions (`await expect(locator).toBeVisible()`). Never `page.waitForTimeout`.
- Each test is independent: it creates its own data (API call or fixture) and never depends on another test.
- Log in once with `storageState`, not through the UI in every test.
- Keep traces for failures: `trace: "on-first-retry"`.

*PT: E2E só para os fluxos críticos, procurando elementos pelo papel e pelo label, sem esperas fixas, cada teste com os próprios dados e login feito uma vez só.*
```ts
test("should confirm the order when the customer pays with a valid card", async ({ page }) => {
  await page.goto("/products/1");

  await page.getByRole("button", { name: "Add to cart" }).click();
  await page.getByRole("link", { name: "Checkout" }).click();
  await page.getByLabel("Card number").fill("4242424242424242");
  await page.getByRole("button", { name: "Pay" }).click();

  await expect(page.getByText("Order confirmed")).toBeVisible();
});
```

## 11. Configuration
```ts
// vite.config.ts
import { defineConfig } from "vitest/config";
import react from "@vitejs/plugin-react";

export default defineConfig({
  plugins: [react()],
  test: {
    environment: "jsdom",
    setupFiles: "./src/test/setup.ts",
    restoreMocks: true,
    coverage: { provider: "v8", thresholds: { lines: 80 } },
  },
});
```
```ts
// src/test/setup.ts
import "@testing-library/jest-dom/vitest";
import { cleanup } from "@testing-library/react";
import { afterAll, afterEach, beforeAll } from "vitest";
import { server } from "./mocks/server";

beforeAll(() => server.listen({ onUnhandledRequest: "error" }));
afterEach(() => {
  cleanup();
  server.resetHandlers();
  localStorage.clear();
});
afterAll(() => server.close());
```

## 12. Commands
- Unit and component tests: `cd frontend && npm test` (`"test": "vitest run"`)
- Coverage: `cd frontend && npm run coverage` (`"coverage": "vitest run --coverage"`)
- E2E: `cd e2e && npx playwright test` (backend and frontend must be running)
