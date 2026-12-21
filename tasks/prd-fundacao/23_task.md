# Tarefa 23: Revisão: tela com erro destrava ao navegar, erros de campo com foco, trace sem senha

| Campo | Valor |
|---|---|
| Depende de | 20 |
| Paralelizável | não |
| Requisitos | RF-03, PRD §9 (`revisao.md`: importantes 3, 4 e 5) |
| Techspec | seções 6 e 9 |

## Objetivo

Uma tela com erro volta ao normal ao navegar; erros do servidor presos a um campo levam o foco ao campo; o trace do setup do E2E não grava a senha.

## Arquivos

- **Criar:**
  - frontend/src/components/RouteErrorBoundary.tsx
- **Alterar:**
  - frontend/src/components/AppShell.tsx, frontend/src/App.tsx
  - frontend/src/utils/formErrors.ts, frontend/src/utils/fieldErrors.ts
  - e2e/playwright.config.ts
  - testes correspondentes
- **Não tocar:** migrations já existentes, `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. `ErrorBoundary` com `resetKeys={[pathname]}`.
3. `setError(..., { shouldFocus: true })` no primeiro erro de campo vindo do servidor.
4. Projeto `setup` do Playwright com `trace: "off"`.

## Testes

- [x] Tela que lança erro: navegar mostra a nova tela
- [x] 409 de CNPJ leva o foco ao campo CNPJ

## Critérios de pronto

- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

- `RouteErrorBoundary` (novo) junta o `ErrorBoundary` com `resetKeys={[pathname]}`; usado no `App` e no `AppShell`.
- Erros de campo vindos do servidor: `shouldFocus` no erro de regra (`applyServerFieldErrors`) e no primeiro erro de validação (`applyValidationErrors`). O foco no campo faz o leitor de tela ler a mensagem pelo `aria-describedby`.
- Playwright: projeto `setup` com `trace: "off"`, para o trace de uma nova tentativa no CI não guardar a senha do platform admin.
- Verificação: lint 0, typecheck 0, 245 testes, 97,1% de linhas, build OK; E2E 3/3.
