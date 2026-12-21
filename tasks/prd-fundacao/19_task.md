# Tarefa 19: E2E do fluxo principal

| Campo | Valor |
|---|---|
| Depende de | 15, 16, 17, 18 |
| Paralelizável | não |
| Requisitos | RF-01, RF-03, RF-05, RF-07, RF-10, RF-14 (metas da seção 3) |
| Techspec | seção 9 (E2E) |

## Objetivo

Testes Playwright em `e2e/` provam o onboarding completo e o "esqueci a senha" ponta a ponta, lendo os e-mails na API do Mailpit.

## Arquivos

- **Criar:**
  - e2e/package.json, playwright.config.ts, tsconfig.json
  - e2e/support/mailpit.ts (busca o último e-mail e extrai o link)
  - e2e/tests/onboarding.spec.ts
  - e2e/tests/password-reset.spec.ts
- **Alterar:**
  - AGENTS.md (se o comando de E2E mudar)
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. Seguir `tests-frontend.md` (seção de E2E).
2. Onboarding: platform admin entra → cadastra empresa (CNPJ único por execução) → link do convite no Mailpit → aceite com senha e termos → admin logado vê a faixa do teste → convida outro admin → logout.
3. Esqueci a senha: pedir → link no Mailpit → nova senha → entrar com ela.
4. Dados isolados por execução (e-mails e CNPJs únicos).

## Testes

- [ ] onboarding.spec.ts
- [ ] password-reset.spec.ts

## Critérios de pronto

- [ ] Os dois fluxos passam com backend, frontend e docker-compose rodando
- [ ] Comando de verificação passa: `cd e2e && npx playwright test`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

Precisa do backend rodando com migrations aplicadas no banco local: peça para eu subir (restrição do AGENTS.md).
