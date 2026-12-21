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

- [ ] apiClient envia o header CSRF em POST e não envia em GET
- [ ] apiClient converte Problem Details em ApiError com os campos
- [ ] apiClient lança ApiError com status em erro sem corpo
- [ ] NotFoundView renderiza a mensagem e o link para o início

## Critérios de pronto

- [ ] `npm run build` gera o PWA (manifest + service worker)
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

Carregue a skill `react-frontend` antes de escrever código. Só npm. Fixe as versões no `package-lock.json`.
