# JavaScript and TypeScript Rules

Follow these rules whenever you write or change JavaScript or TypeScript code (frontend and E2E). Also follow `code-standards.md`, `tests.md` and, for frontend code, the `react-frontend` skill and `tests-frontend.md`.
All code, names and identifiers are in English. Lines starting with *PT:* are short Portuguese notes for the human reader; never write Portuguese comments in code.

## 1. const by default, never var
Use `const`. Use `let` only when the variable is reassigned. Never use `var`.
*PT: `const` sempre; `let` só se o valor for trocado depois; `var` nunca.*
```ts
// Bad
var total = 0;
let taxRate = 0.1;

// Good
const taxRate = 0.1;
let attempts = 0;
attempts++;
```

## 2. Strict equality: === and !==
Always compare with `===` and `!==`. Never use `==` or `!=`.
*PT: `==` converte os tipos antes de comparar (`0 == ""` é `true`). Use sempre `===` e `!==`.*
```ts
// Bad
if (status == "ACTIVE" || count != 0) { ... }

// Good
if (status === "ACTIVE" || count !== 0) { ... }
```

## 3. Never any
Never use `any`, explicitly or implicitly. When the type is truly unknown (API response, `JSON.parse`, `catch`), use `unknown` and narrow it before use. `tsconfig.json` has `"strict": true`.
*PT: `any` desliga a checagem de tipos. Se não sabe o tipo, use `unknown` e confira antes de usar.*
```ts
// Bad
function parseUser(json: string): any { return JSON.parse(json); }

// Good
function parseUser(json: string): User {
  const data: unknown = JSON.parse(json);
  if (!isUser(data)) throw new Error("Invalid user payload");
  return data;
}
```

## 4. Type parameters and object returns
Type every function parameter. Declare the return type of exported functions and of every function that returns an object. Model data with `type` (or `interface`), never with loose objects.
*PT: todo parâmetro tem tipo. Função exportada ou que devolve objeto tem o tipo de retorno escrito.*
```ts
// Bad
export function createOrder(customer, items) {
  return { customerId: customer.id, items, total: sum(items) };
}

// Good
type Order = { customerId: string; items: OrderItem[]; total: number };

export function createOrder(customer: Customer, items: OrderItem[]): Order {
  return { customerId: customer.id, items, total: sum(items) };
}
```

## 5. function for main functions, arrows for callbacks
Declare the main functions of a file (exported functions, top-level functions, React components) with `function`. Use arrow functions for callbacks (`map`, `filter`, `reduce`, `then`, event handlers) and short inline functions.
*PT: as funções principais do arquivo usam `function`. Arrow function fica para callbacks e funções curtas dentro de outras.*
```ts
// Bad
export const calculateTotal = (items: OrderItem[]): number => {
  return items.reduce(function (sum, item) { return sum + item.price * item.quantity; }, 0);
};

// Good
export function calculateTotal(items: OrderItem[]): number {
  return items.reduce((sum, item) => sum + item.price * item.quantity, 0);
}
```

## 6. Ternaries without nesting
Use a ternary only for one simple condition. Never nest ternaries. For more cases, use early returns or a lookup object.
*PT: ternário só com uma condição. Se precisar de outro dentro, troque por `if` com `return` ou por um objeto de mapeamento.*
```ts
// Bad
const label = status === "PAID" ? "Paid" : status === "PENDING" ? "Pending" : "Canceled";

// Good
const STATUS_LABELS: Record<OrderStatus, string> = { PAID: "Paid", PENDING: "Pending", CANCELED: "Canceled" };
const label = STATUS_LABELS[status];

// Good: one condition
const badgeColor = isActive ? "green" : "gray";
```

## 7. Modern syntax
- Use `??` for defaults and `?.` for optional access. Use `||` only for boolean logic.
- Never use the non-null assertion `!`. Check the value instead.
- Use template literals instead of string concatenation.
- Prefer union types of string literals over `enum`.
- Use named exports, not default exports (except where a framework requires default).
- Use `import type` for type-only imports.

*PT: `??` não troca `0` nem `""` pelo padrão (o `||` troca). `!` mente para o compilador. Union type (`"PAID" | "PENDING"`) é mais simples que `enum`. Export com nome facilita achar e renomear.*
```ts
// Bad
const pageSize = options.pageSize || 20;   // 0 becomes 20
const city = user!.address!.city;

// Good
const pageSize = options.pageSize ?? 20;
const city = user?.address?.city ?? "Unknown";
type OrderStatus = "PAID" | "PENDING" | "CANCELED";
```

## 8. npm only
Use npm to install and run everything (no yarn, no pnpm). Commit `package-lock.json`. Ask before adding a dependency.
*PT: só npm, com o `package-lock.json` no Git. Dependência nova, pergunte antes.*

## 9. Lint and type-check after every task
When you finish a task, run `npm run lint` and `npm run typecheck`. Fix every error and warning you introduced before saying the task is done.
*PT: terminou a tarefa? Rode o lint e a checagem de tipos e corrija tudo antes de dizer que acabou.*
```json
// package.json
"scripts": {
  "lint": "eslint .",
  "typecheck": "tsc --noEmit"
}
```
```js
// eslint.config.js: the rules above, enforced
import js from "@eslint/js";
import tseslint from "typescript-eslint";

export default tseslint.config(js.configs.recommended, ...tseslint.configs.strict, {
  rules: {
    "no-var": "error",
    "prefer-const": "error",
    eqeqeq: ["error", "always"],
    "no-nested-ternary": "error",
    "prefer-arrow-callback": "error",
    "prefer-template": "error",
    "@typescript-eslint/no-explicit-any": "error",
    "@typescript-eslint/no-non-null-assertion": "error",
    "@typescript-eslint/explicit-module-boundary-types": "error",
    "@typescript-eslint/consistent-type-imports": "error",
  },
});
```
