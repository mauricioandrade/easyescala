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

- [ ] SubscriptionServiceIT: trial criado com fim = hoje + dias; mudança grava histórico com autor e nota
- [ ] SubscriptionWriteGuardIT: suspensa → POST de convite 403 com a mensagem; GET 200; logout e marcar aviso como lido continuam funcionando
- [ ] SubscriptionControllerIT: dias restantes calculados; empresa B não aparece para A

## Critérios de pronto

- [ ] RF-23 e RF-24 atendidos (serviço do RF-19 pronto para o platform)
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

A cobrança nunca apaga dados (domain.md §7).
