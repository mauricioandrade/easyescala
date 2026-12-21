# Tarefa 13: Job do período de teste e endpoints de avisos

| Campo | Valor |
|---|---|
| Depende de | 5, 12 |
| Paralelizável | sim (com 9 e 11) |
| Requisitos | RF-21, RF-22, RF-24 |
| Techspec | seções 3 (eventos), 5 (notifications), 7 (job) |

## Objetivo

Um job diário envia os avisos de 7 e 1 dia aos admins (no app e por e-mail) uma única vez e suspende a empresa no dia seguinte ao fim do teste; os admins leem os avisos na API.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/billing/service/ (TrialLifecycleJob, TrialSchedule)
  - backend/src/main/java/br/com/easyescala/billing/TrialMilestoneReached.java
  - backend/src/main/java/br/com/easyescala/notification/service/TrialMilestoneListener.java
  - backend/src/main/java/br/com/easyescala/notification/web/v1/ (NotificationControllerV1, NotificationV1)
  - backend/src/test/java/br/com/easyescala/billing/ (TrialScheduleTest, TrialLifecycleIT) + backend/src/test/java/br/com/easyescala/notification/NotificationControllerIT.java
- **Alterar:** —
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. `TrialSchedule` (puro): dias restantes, marco devido (D7 quando faltam ≤ 7, D1 quando falta ≤ 1) e se deve suspender (hoje > `trial_ends_on`).
2. `TrialLifecycleJob` (`@Scheduled(cron = "0 0 6 * * *", zone = "America/Sao_Paulo")`, modo sistema): para cada `TRIAL`, insere em `trial_notifications` (a PK garante uma vez só) e publica `TrialMilestoneReached`; suspende com histórico de autor sistema.
3. `TrialMilestoneListener`: busca os admins ativos (API do identity) e chama `NotificationService` + `EmailSender`.
4. `GET /api/v1/notifications?unread=` e `POST /api/v1/notifications/{id}/read`.

## Testes

- [x] TrialScheduleTest: viradas de dia com Clock fixo em São Paulo (23:59/00:00), D7, D1, suspensão no dia seguinte ao fim
- [x] TrialLifecycleIT: rodar o job duas vezes gera um aviso só por admin; suspende e grava o histórico; empresa ACTIVE não é tocada
- [x] NotificationControllerIT: lista os não lidos, marca como lido; aviso de outro usuário ou empresa → 404

## Critérios de pronto

- [x] RF-21 e RF-22 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Dependência permitida `billing → identity` (techspec §3) para listar os admins.

**Feito (2026-12-21), notas:**
- **Desvio do arquivo:** o `TrialMilestoneListener` ficou em `billing/service`, não em `notification`. O `identity` já depende do `notification` (envio de e-mail); um ouvinte no `notification` que lista os admins pelo `identity` criaria o ciclo `identity ↔ notification`. Com o ouvinte no billing: `billing → identity → notification`, sem ciclo.
- API nova do identity: `CompanyAdminDirectory.activeAdmins(companyId)` → `AdminContact(userId, name, email)`.
- O job processa cada empresa numa transação própria (`TrialCompanyProcessor`); a falha de uma não para as outras. A idempotência vem do `INSERT ... ON CONFLICT DO NOTHING` em `trial_notifications`: o evento só sai quando a linha é nova.
- Teste de 3 dias ou menos: só o D1 é enviado (não há D7 atrasado). No dia do fim ainda é D1; no dia seguinte, a suspensão (sem aviso).
- Os avisos usam o tipo `TRIAL_ENDING`. A mensagem diz "Fale com o suporte do EasyEscala"; o contato do suporte ainda não está definido.
- `GET /api/v1/notifications?unread=true` e `POST /api/v1/notifications/{id}/read` valem para o usuário da sessão na empresa ativa.
