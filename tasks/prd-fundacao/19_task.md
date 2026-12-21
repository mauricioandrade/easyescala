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

- [x] onboarding.spec.ts
- [x] password-reset.spec.ts

## Critérios de pronto

- [x] Os dois fluxos passam com backend, frontend e docker-compose rodando
- [x] Comando de verificação passa: `cd e2e && npx playwright test`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Precisa do backend rodando com migrations aplicadas no banco local: peça para eu subir (restrição do AGENTS.md).

- Dependências do `e2e/` (aprovadas): `@playwright/test`, `typescript` e `@types/node`. No WSL o Chromium precisa das bibliotecas do sistema: `sudo env "PATH=$PATH" npx playwright install-deps chromium` (uma vez).
- O login do platform admin vem de `EASYESCALA_BOOTSTRAP_ADMIN_*` no `.env` da raiz (lido com `process.loadEnvFile`); ele entra pela tela uma vez (`auth.setup.ts`) e a sessão é reaproveitada (`storageState` em `.auth/`, fora do git).
- O E2E achou um defeito real do frontend, corrigido em commit próprio: num navegador sem o cookie `XSRF-TOKEN`, o primeiro "Entrar" recebia 403 e mostrava "Algo deu errado". O `apiClient` agora busca o cookie (`GET /api/v1/auth/session`) antes da primeira chamada que altera dados. Os testes com MSW não pegavam isso porque não simulam o CSRF.
- Cada teste cria os próprios dados (CNPJ válido sorteado e e-mails únicos). O de "esqueci a senha" cria a empresa e aceita o convite pela API.
- Limite de tentativas: as rotas `/api/v1/public/` aceitam 20 chamadas por minuto por IP. Uma execução usa cerca de 8; rodar a suíte várias vezes seguidas (`--repeat-each`) estoura o limite e dá 429. É o comportamento esperado; não mudei o backend.
- Atenção: quando um teste falha, o `error-context.md` em `test-results/` (fora do git) mostra o valor dos campos da tela, inclusive senhas. Apague a pasta depois de olhar.
