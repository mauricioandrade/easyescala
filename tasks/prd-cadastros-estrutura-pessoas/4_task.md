# Tarefa 4: identity: V8, convite de gestor, escopo na requisição e limpeza ao arquivar setor

| Campo | Valor |
|---|---|
| Depende de | 1, 2 |
| Paralelizável | sim (com 3) |
| Requisitos | RF-05, RF-23, RF-25, RF-26 |
| Techspec | seções 3 (Escopo, Convites), 4 (V8), 5 (Gestores e convites) |

## Objetivo

O admin convida gestores com setores; ao aceitar, o gestor tem os setores no `AccessScope`; arquivar um setor tira o setor dos escopos e dos convites pendentes.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V8__manager_scopes_and_invitation_targets.sql
  - backend/src/main/java/br/com/easyescala/identity/data/ManagerScope.java + ManagerScopeRepository.java
  - backend/src/main/java/br/com/easyescala/identity/data/InvitationDepartment.java (ou coleção na Invitation)
  - backend/src/main/java/br/com/easyescala/identity/service/DepartmentArchivedListener.java
  - backend/src/test/java/br/com/easyescala/identity/invitation/ManagerInvitationIT.java
  - backend/src/test/java/br/com/easyescala/identity/ManagerScopeArchiveIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/identity/data/Invitation.java (+ `employeeId`, setores)
  - backend/src/main/java/br/com/easyescala/identity/service/InvitationGuard.java
  - backend/src/main/java/br/com/easyescala/identity/InvitationService.java
  - backend/src/main/java/br/com/easyescala/identity/service/InvitationTransactions.java
  - backend/src/main/java/br/com/easyescala/identity/service/RequestIdentityResolver.java
  - backend/src/main/java/br/com/easyescala/identity/web/v1/ (CreateInvitationRequestV1, InvitationV1)
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. V8 conforme techspec §4 (`manager_scopes`, `invitations.employee_id`, `invitation_departments`), com RLS.
2. `POST /api/v1/invitations` aceita `MANAGER` com `departmentIds` (≥1, ativos na empresa via `DepartmentDirectory`, senão 404); `EMPLOYEE` aqui → `422 role-not-allowed`. `already-member` vale para admin e gestor.
3. Aceite de convite `MANAGER`: cria a membership e as linhas de `manager_scopes` na mesma transação.
4. `RequestIdentityResolver`: para `MANAGER`, carrega os setores e monta `AccessScope.manager(...)`.
5. `DepartmentArchivedListener` (`@EventListener` síncrono): apaga `manager_scopes` e `invitation_departments` do setor, audita `manager.scope-changed`.
6. `GET /api/v1/invitations?role=` e `InvitationV1.departments`.

## Testes

- [x] ManagerInvitationIT: convite com setores → aceite (conta nova e existente) → `GET /departments` do gestor mostra só os setores dele; sem setor → 400; setor de outra empresa → 404; e-mail já admin → 409 already-member; `EMPLOYEE` → 422
- [x] ManagerScopeArchiveIT: gestor com A e B, arquivar B → próxima requisição só vê A; convite pendente perde B
- [x] MembershipTest/AccessScopeTest atualizados; InvitationIsolationIT continua passando

## Critérios de pronto

- [x] Migration criada como arquivo novo e **não** aplicada no banco local (pedir ao usuário que rode); Testcontainers pode
- [x] RF-05, RF-23, RF-25 atendidos; escopo do gestor pronto para o workforce
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

`identity → company` já é permitido. O token continua nascendo no ouvinte (techspec da Fundação). Não criar FK de `invitations.employee_id` para `employees` (a tabela ainda nem existe, e o identity não conhece o workforce).

**Feito (2026-12-22), notas para as próximas tarefas:**
- **Desvio da techspec:** os setores do convite de gestor ficam numa coluna `invitations.department_ids uuid[]`, e não na tabela `invitation_departments`. Motivo: a tabela precisaria de `company_id` para a RLS, e a coluna já fica protegida pela RLS de `invitations`. Ao arquivar um setor, `array_remove` tira o setor dos convites pendentes. A techspec §4 foi atualizada.
- `InvitationV1`/`InvitationView` devolvem `departmentIds` (só ids; o frontend tem os nomes por `GET /departments`).
- `GET /api/v1/invitations?role=` filtra por papel; `InvitationService.list` recebe `InvitationFilter(status, role)` e usa a consulta única `InvitationRepository.search`.
- `POST /api/v1/invitations` com `MANAGER` sem setores → `400 manager-without-departments`; setor inativo ou de outra empresa → 404; `EMPLOYEE` → `422 role-not-allowed`.
- Aceite cria os `manager_scopes` por `ManagerScopeWriter.grant(membership, departmentIds, grantedBy)`; a tarefa 5 pode reaproveitar para trocar setores.
- `RequestIdentityResolver` monta `AccessScope` com os setores do gestor a cada requisição.
- `invitations.employee_id` foi criada na V8, mas ainda não está mapeada na entidade (fica para a tarefa 11).
- Suporte de teste: `support/ManagerInvitations` (convidar gestor e aceitar como conta nova).
