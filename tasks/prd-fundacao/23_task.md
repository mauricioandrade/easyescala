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

- [ ] Tela que lança erro: navegar mostra a nova tela
- [ ] 409 de CNPJ leva o foco ao campo CNPJ

## Critérios de pronto

- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

—
