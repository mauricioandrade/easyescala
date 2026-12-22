# Tarefa 10: workforce + identity: desligamento, readmissão e job de acesso

| Campo | Valor |
|---|---|
| Depende de | 8, 9 |
| Paralelizável | não |
| Requisitos | RF-15, RF-16, RF-17, RF-18 |
| Techspec | seções 3 (Acesso ao app nas viradas), 5 (dismissal, readmission) |

## Objetivo

Admin e gestor desligam (com data, inclusive futura), cancelam desligamento futuro e readmitem; o acesso ao app acompanha as datas pelo job diário.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/identity/EmployeeAccess.java
  - backend/src/main/java/br/com/easyescala/workforce/service/EmploymentAccessJob.java
  - backend/src/main/java/br/com/easyescala/workforce/web/v1/ (DismissalRequestV1, ReadmissionRequestV1)
  - backend/src/test/java/br/com/easyescala/workforce/EmployeeDismissalIT.java
  - backend/src/test/java/br/com/easyescala/workforce/EmployeeReadmissionIT.java
  - backend/src/test/java/br/com/easyescala/workforce/EmploymentAccessJobIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/workforce/service/ (EmployeeService ou EmploymentService novo)
  - backend/src/main/java/br/com/easyescala/workforce/web/v1/EmployeeControllerV1.java
  - backend/src/test/java/br/com/easyescala/workforce/EmployeeScopeIsolationIT.java
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. `POST /employees/{id}/dismissal` (`If-Match`): data ≥ admissão (`422 dismissal-before-admission`), `422 already-dismissed`. Se a data já passou, revoga o acesso na hora.
2. `DELETE /employees/{id}/dismissal`: só se a data ainda não passou (`422 dismissal-already-effective`).
3. `POST /employees/{id}/readmission` (`If-Match`): `422 employee-not-dismissed`, `admission-before-last-dismissal`; setor ativo e no escopo; limite do plano (`EmployeeLimit`); novo vínculo e atribuição. Admissão hoje ou antes → `EmployeeAccess.restore` na hora.
4. `identity.EmployeeAccess`: `revoke(companyId, userId)` (só membership `EMPLOYEE`: desativa, encerra sessões, revoga convites pendentes) e `restore(companyId, userId)`; ambos idempotentes; `runAsSystem` quando chamados pelo job.
5. `EmploymentAccessJob` 00:05 `America/Sao_Paulo`: desligamentos de hoje−7 a ontem → revoke; readmissões de hoje−7 a hoje → restore; por empresa, com o `TenantContext` certo.
6. Auditoria `employee.dismissed`, `dismissal-cancelled`, `readmitted`, `employee-access.revoked/restored`.

## Testes

- [ ] EmployeeDismissalIT: desligado hoje conta como ativo hoje e não amanhã; data futura segue ativo; cancelar futura; data antes da admissão 422
- [ ] EmployeeReadmissionIT: readmissão válida, data antes do último desligamento 422, limite cheio 422, histórico com dois vínculos
- [ ] EmploymentAccessJobIT: no dia seguinte ao desligamento a sessão do funcionário cai e o login falha; readmissão reativa na data; rodar duas vezes não muda nada; membership de gestor não é desativada
- [ ] Isolamento: gestor de A desligando/readmitindo funcionário de B → 404

## Critérios de pronto

- [ ] RF-15 a RF-18 atendidos
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Referência de job: `billing/service/TrialLifecycleJob` + `TrialCompanyProcessor`. O funcionário ainda não tem `user_id` antes da tarefa 11: nos ITs, ligue pelo fixture ou deixe o cenário de sessão para a 11, mas sem deixar o job sem teste.
