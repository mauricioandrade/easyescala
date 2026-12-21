# Tarefa 12: Módulo billing: assinatura, histórico e barreira de somente leitura

| Campo | Valor |
|---|---|
| Depende de | 4, 7 |
| Paralelizável | sim (com 8 e 10) |
| Requisitos | RF-19 (serviço), RF-23, RF-24 |
| Techspec | seções 4 (V6), 5 (subscription e barreira), 7 |

## Objetivo

Cada empresa tem uma assinatura com histórico de mudanças; empresas suspensas ficam somente leitura; o admin vê o status e os dias restantes do teste.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V6__create_subscriptions.sql
  - backend/src/main/java/br/com/easyescala/billing/ (SubscriptionService, SubscriptionChange, ActiveEmployeeCounter, SubscriptionStatus)
  - backend/src/main/java/br/com/easyescala/billing/data/ (Subscription, SubscriptionHistory, TrialNotification + repositórios)
  - backend/src/main/java/br/com/easyescala/billing/web/ (SubscriptionWriteGuardFilter, v1/SubscriptionControllerV1, v1/SubscriptionV1)
  - backend/src/test/java/br/com/easyescala/billing/ (SubscriptionServiceIT, SubscriptionWriteGuardIT, SubscriptionControllerIT)
- **Alterar:** —
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. V6 com as três tabelas e RLS.
2. `SubscriptionService.startTrial(companyId, plan, maxActiveEmployees, trialDays)`, `change(companyId, SubscriptionChange, actorId, note)` (grava o histórico de/para em JSON, `@Version`), `findForCompany`, `history(...)`.
3. `ActiveEmployeeCounter` (porta) com implementação provisória que devolve 0.
4. `SubscriptionWriteGuardFilter`: empresa ativa `SUSPENDED`/`CANCELLED` + método de escrita → 403 `subscription-suspended`, exceto as rotas liberadas da techspec §5.
5. `GET /api/v1/subscription` com `trialDaysLeft` (Clock, fuso de São Paulo).

## Testes

- [x] SubscriptionServiceIT: trial criado com fim = hoje + dias; mudança grava histórico com autor e nota
- [x] SubscriptionWriteGuardIT: suspensa → POST de convite 403 com a mensagem; GET 200; logout e marcar aviso como lido continuam funcionando
- [x] SubscriptionControllerIT: dias restantes calculados; empresa B não aparece para A

## Critérios de pronto

- [x] RF-23 e RF-24 atendidos (serviço do RF-19 pronto para o platform)
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

A cobrança nunca apaga dados (domain.md §7).

**Feito (2026-12-21), notas para as próximas tarefas:**
- API pública: `SubscriptionService.startTrial(companyId, TrialRequest(plan, max, trialDays), actorId)`, `change(companyId, SubscriptionChange, ChangeContext(actorId, note, expectedVersion))` → `412 stale-version` se a versão não bater (o platform faz o `If-Match`/`ETag` com `SubscriptionView.version()`), `findForCompany`, `history`, `isReadOnly`. Mudança sem diferença real não grava histórico.
- O histórico é gravado e lido por `SubscriptionHistoryStore` (JdbcClient + jsonb), sem entidade JPA: o Hibernate 7 com Jackson 3 não mapeia `jsonb` de forma simples. A tabela é append-only para o app (`REVOKE UPDATE, DELETE`).
- `trial_notifications` foi criada na V6; a entidade/store fica para a tarefa 14 (job do teste).
- `trialDaysLeft` = dias entre hoje (`Clock`, São Paulo) e `trialEndsOn`, no mínimo 0; `null` fora de `TRIAL`.
- `SubscriptionWriteGuardFilter` é um filtro de servlet comum (fora do `SecurityConfig`), que roda dentro da cadeia de segurança, depois do `ActiveMembershipFilter`, e por isso enxerga o `TenantContext`. Platform admin não passa pela barreira.
- `ActiveEmployeeCounter` (porta do billing) tem a implementação provisória `NoEmployeesYetCounter` (0). O workforce deve substituí-la (remover o provisório).
- Testes: `PlatformAdminBootstrapIT` agora tira a marca `platform_admin` dos existentes em vez de apagá-los (o histórico tem FK para `users`).
