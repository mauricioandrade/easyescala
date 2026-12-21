# Tarefa 2: Esqueleto do frontend PWA

| Campo | Valor |
|---|---|
| Depende de | — |
| Paralelizável | sim |
| Requisitos | RNF (base do frontend) |
| Techspec | seção 6, 10 (frontend) |

## Objetivo

Existe um app Vite + React + TypeScript em `frontend/` com Tailwind, shadcn/ui, React Router, TanStack Query, PWA, Vitest + Testing Library + MSW e ESLint, com o `apiClient` pronto e testado.

## Arquivos

- **Criar:**
  - frontend/ (Vite react-ts: package.json, vite.config.ts, tsconfig*.json, index.html, src/main.tsx, src/App.tsx)
  - frontend/components.json + src/components/ui/ (button, input, label, card, alert, badge, table, dialog, sonner)
  - frontend/src/services/apiClient.ts + apiClient.test.ts
  - frontend/src/types/apiError.ts
  - frontend/src/test/setup.ts, src/test/mocks/server.ts, handlers.ts
  - frontend/src/views/NotFoundView.tsx
- **Alterar:** —
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. `npm create vite@latest frontend -- --template react-ts`; `"strict": true`; scripts `dev`, `build`, `lint`, `typecheck`, `test` (`vitest run`), `coverage`, `generate:api` (`openapi-typescript http://localhost:8080/v3/api-docs -o src/types/api.ts`).
2. Tailwind + shadcn/ui (`npx shadcn@latest init`), adicionando só os componentes listados.
3. React Router com `NotFoundView`; `QueryClientProvider`; `StrictMode`.
4. `vite-plugin-pwa`: manifest (nome EasyEscala, ícones provisórios, `lang: pt-BR`), service worker só com o shell.
5. Proxy do Vite: `/api` → `http://localhost:8080`.
6. `apiClient`: `fetch` com `credentials: "include"`; lê o cookie `XSRF-TOKEN` e envia `X-XSRF-TOKEN` em métodos mutáveis; converte `application/problem+json` em `ApiError { status, type, title, detail, errors? }`; `204` devolve `undefined`.
7. Vitest (jsdom, setup com jest-dom e MSW `onUnhandledRequest: "error"`), cobertura v8 com mínimo de 80%.
8. ESLint com `eslint-plugin-react-hooks` (setup da skill `react-frontend`).

## Testes

- [x] apiClient envia o header CSRF em POST e não envia em GET
- [x] apiClient converte Problem Details em ApiError com os campos
- [x] apiClient lança ApiError com status em erro sem corpo
- [x] NotFoundView renderiza a mensagem e o link para o início

## Critérios de pronto

- [x] `npm run build` gera o PWA (manifest + service worker)
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Carregue a skill `react-frontend` antes de escrever código. Só npm. Fixe as versões no `package-lock.json`.

**Feito (2026-12-21):** o template do Vite agora traz TypeScript 7 e oxlint. O typescript-eslint suporta só TS < 6.1, então o TypeScript ficou fixo em `~6.0` e o lint é ESLint (`typescript-eslint` strict + `react-hooks`), como manda a regra. O `openapi-typescript` declara peer `typescript@^5`: há um `overrides` no `package.json` apontando para o TS do projeto (validar a geração na tarefa 15). O shadcn atual usa **Base UI** (não Radix), o pacote `cn` (substitui `clsx` + `tailwind-merge`), a fonte Geist e `next-themes` (exigido pelo `sonner`). MSW 3: a opção é `onUnhandledFrame` (regra `tests-frontend.md` corrigida). React Router 8 com `BrowserRouter`/`Routes`. A skill `react-frontend` (regra 16) cita `react-error-boundary`, que não está na lista aprovada: **perguntar antes da tarefa 15**.
