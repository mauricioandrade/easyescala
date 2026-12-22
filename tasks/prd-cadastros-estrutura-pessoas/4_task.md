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

- [ ] ManagerInvitationIT: convite com setores → aceite (conta nova e existente) → `GET /departments` do gestor mostra só os setores dele; sem setor → 400; setor de outra empresa → 404; e-mail já admin → 409 already-member; `EMPLOYEE` → 422
- [ ] ManagerScopeArchiveIT: gestor com A e B, arquivar B → próxima requisição só vê A; convite pendente perde B
- [ ] MembershipTest/AccessScopeTest atualizados; InvitationIsolationIT continua passando

## Critérios de pronto

- [ ] Migration criada como arquivo novo e **não** aplicada no banco local (pedir ao usuário que rode); Testcontainers pode
- [ ] RF-05, RF-23, RF-25 atendidos; escopo do gestor pronto para o workforce
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

`identity → company` já é permitido. O token continua nascendo no ouvinte (techspec da Fundação). Não criar FK de `invitations.employee_id` para `employees` (a tabela ainda nem existe, e o identity não conhece o workforce).
