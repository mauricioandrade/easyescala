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

- [ ] TrialScheduleTest: viradas de dia com Clock fixo em São Paulo (23:59/00:00), D7, D1, suspensão no dia seguinte ao fim
- [ ] TrialLifecycleIT: rodar o job duas vezes gera um aviso só por admin; suspende e grava o histórico; empresa ACTIVE não é tocada
- [ ] NotificationControllerIT: lista os não lidos, marca como lido; aviso de outro usuário ou empresa → 404

## Critérios de pronto

- [ ] RF-21 e RF-22 atendidos
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

Dependência permitida `billing → identity` (techspec §3) para listar os admins.
