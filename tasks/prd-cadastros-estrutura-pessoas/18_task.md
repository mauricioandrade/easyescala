# Tarefa 18: E2E do fluxo principal

| Campo | Valor |
|---|---|
| Depende de | 13, 14, 15, 16, 17 |
| Paralelizável | não |
| Requisitos | Fluxos 1, 2, 5 e 6 do PRD |
| Techspec | seção 9 (E2E) |

## Objetivo

Um teste Playwright prova o fluxo principal de ponta a ponta.

## Arquivos

- **Criar:**
  - e2e/tests/cadastros.spec.ts (nome final conforme o padrão da pasta)
- **Alterar:**
  - e2e/ (helpers de Mailpit e login, se precisar)
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. Platform admin cria a empresa (ou reaproveitar helper da Fundação) e o admin entra.
2. Admin cria unidade e setor, cadastra um funcionário com e-mail e vê "1 de N funcionários".
3. Admin convida gestor do setor; e-mail lido na API do Mailpit; gestor aceita e entra; vê só os funcionários do setor dele.
4. Gestor convida o funcionário; funcionário aceita e vê "Meus dados" com "sua escala ainda não foi publicada".
5. Logout.

## Testes

- [x] cadastros.spec.ts passa com docker-compose, backend e frontend rodando

## Critérios de pronto

- [x] Fluxo principal do PRD verde no Playwright
- [x] Comando: `cd e2e && npx playwright test`
- [x] Testes do backend e do frontend continuam passando
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Precisa das migrations V7–V9 aplicadas no banco local: pedir ao usuário antes de rodar. Login do platform admin vem de `EASYESCALA_BOOTSTRAP_ADMIN_*` no `.env`.

- Spec em `e2e/tests/cadastros.spec.ts`, helpers de tela em `e2e/support/cadastros.ts` e gerador de CPF válido em `support/uniqueData.ts`. A empresa nasce pela API (helper da Fundação); o resto do fluxo é pela interface, com o Mailpit para os links.
- Seletores com `exact: true`: sem isso, `getByLabel("Nome")` casava com "Buscar por nome ou CPF" da lista enquanto a tela de cadastro carregava.
- Rodado duas vezes seguidas com os 4 testes E2E verdes. Backend sem mudança desde o último `./mvnw verify` verde; frontend com 335 testes, lint e typecheck limpos, já com o `types/api.ts` regenerado (commit separado). O `DepartmentV1` do OpenAPI continua colidindo (ver tarefa 13).
