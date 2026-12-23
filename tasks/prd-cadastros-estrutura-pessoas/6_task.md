# Tarefa 6: workforce: V9, entidades, estado derivado, cadastro e consulta com escopo, aviso de jornada

| Campo | Valor |
|---|---|
| Depende de | 1, 2, 4 |
| Paralelizável | sim (com 5) |
| Requisitos | RF-06, RF-07, RF-08, RF-09, RF-26 |
| Techspec | seções 3 (Setor atual, Estado, Aviso), 4 (V9), 5 (Funcionários), 8 |

## Objetivo

O módulo `workforce` existe: admin e gestor cadastram e consultam funcionários dentro do escopo, com estado derivado das datas e aviso de jornada acima do limite legal.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V9__create_workforce.sql
  - backend/src/main/java/br/com/easyescala/workforce/package-info.java (se o Modulith precisar)
  - backend/src/main/java/br/com/easyescala/workforce/data/ (Employee, Employment, DepartmentAssignment + repositórios)
  - backend/src/main/java/br/com/easyescala/workforce/service/ (EmployeeService, EmployeeStatus, EmployeeTimeline, ContractHoursWarnings)
  - backend/src/main/java/br/com/easyescala/workforce/web/v1/ (EmployeeControllerV1, CreateEmployeeRequestV1, EmployeeDetailV1, WarningV1)
  - backend/src/test/java/br/com/easyescala/workforce/service/EmployeeTimelineTest.java
  - backend/src/test/java/br/com/easyescala/workforce/service/ContractHoursWarningTest.java
  - backend/src/test/java/br/com/easyescala/workforce/web/v1/EmployeeControllerIT.java
  - backend/src/test/java/br/com/easyescala/workforce/EmployeeScopeIsolationIT.java
- **Alterar:**
  - backend/src/test/java/br/com/easyescala/company/RlsIT.java (tabelas novas)
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. V9 conforme techspec §4, com RLS e sem `DELETE` para o app.
2. `EmployeeTimeline` (Java puro, recebe `LocalDate hoje`): estado `ACTIVE`/`FUTURE_ADMISSION`/`DISMISSED`, setor atual e setor pendente, a partir dos vínculos e atribuições.
3. `POST /api/v1/employees`: setor ativo e no escopo (senão 404); CPF válido e único (`409 cpf-already-registered` / `cpf-belongs-to-dismissed-employee` com `employeeId` só se no escopo); e-mail único entre não desligados (`409 email-in-use`); cria o vínculo e a atribuição inicial. `sendInvitation` é ignorado até a tarefa 11.
4. `GET /api/v1/employees/{id}` com `ETag`; repositório recebe o `AccessScope` (leitura: setor atual ou pendente no escopo).
5. `ContractHoursWarnings`: compara `weeklyContractHours` com `LaborPolicyProvider.forDate(max(hoje, admissão))`; `warnings[]` com código `CONTRACT_ABOVE_WEEKLY_LIMIT`, `LEGAL_WARNING`, mensagem em português e fonte; nunca salvo.
6. Auditoria `employee.created` só com ids (nunca CPF).

## Testes

- [x] EmployeeTimelineTest: viradas de dia (admissão hoje/amanhã, desligamento hoje/ontem), transferência futura, readmissão
- [x] ContractHoursWarningTest: 43 h hoje avisa, 42 h não; admissão em 2028-01-10 com 42 h avisa (40 h)
- [x] EmployeeControllerIT: criar (ativo e admissão futura), CPF inválido 400, CPF duplicado 409, CPF de desligado 409 com id, e-mail em uso 409, setor arquivado 404, detalhe com ETag e warnings
- [x] EmployeeScopeIsolationIT (começa aqui, cresce nas tarefas 7–11): gestor de A criando em B → 404; lendo funcionário de B → 404; admin da empresa B → 404; funcionário (EMPLOYEE) → 403
- [x] RlsIT estendido: contexto de A não vê `employees` de B
- [x] ModularityTest passa com o módulo novo

## Critérios de pronto

- [x] Migration criada como arquivo novo e **não** aplicada no banco local (pedir ao usuário que rode); Testcontainers pode
- [x] RF-06 a RF-09 atendidos; nenhum CPF em log
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Datas sempre pelo `Clock` em `America/Sao_Paulo`. API em horas decimais, banco em minutos. `Employee` com `@Version` (api.md §7). Ainda sem limite do plano (tarefa 8).

**Feito (2026-12-22), notas para as próximas tarefas:**
- `employees.cpf` é `varchar(11)` com check de 11 dígitos, como o `cnpj` da empresa (o Hibernate valida `char` como `bpchar` e recusa). Techspec §4 atualizada.
- O teste do aviso de jornada virou `ContractHoursWarningIT`, porque usa as vigências reais da V7 e não um stub.
- `workforce.service.EmployeeTimelines` (público): `today()`, `of(ids)`, `requireReadable(scope, id)` → `ScopedEmployee(employee, timeline)`. As tarefas 7–10 devem criar um `requireWritable` ao lado dele.
- `EmployeeTimeline` é Java puro (`status`, `currentPosting`, `pendingPosting`, `scheduledDismissalDate`, `isActiveOn`, `isReadableBy`/`isWritableBy`).
- `BusinessException` aceita `properties` (vão no Problem Details, ex.: `employeeId`). `shared.web.EntityTag` é o `ETag`/`If-Match` genérico para as rotas de funcionário.
- `appAccess` no detalhe ainda é só `NONE`/`ACTIVE` (pelo `user_id`); a tarefa 11 completa com `INVITED`/`INACTIVE`.
- `sendInvitation` é aceito e ignorado (tarefa 11). Ainda não há limite do plano (tarefa 8).
- `DepartmentDirectory.findAnyIn` devolve setores arquivados também (histórico).
- Suporte de teste: `support/CpfFixture`, `support/EmployeeApi` (`NewEmployeeJson` com `with*`).
- Migration V9 criada e **não** aplicada no banco local.
