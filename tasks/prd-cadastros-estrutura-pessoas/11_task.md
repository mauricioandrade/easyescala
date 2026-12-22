# Tarefa 11: workforce + identity: convite de funcionário, aceite e Meus dados

| Campo | Valor |
|---|---|
| Depende de | 10 |
| Paralelizável | não |
| Requisitos | RF-28, RF-29, RF-30, RF-31 |
| Techspec | seções 3 (Convites), 5 (invitation, me/employee) |

## Objetivo

Admin e gestor convidam funcionários; o aceite liga o cadastro ao usuário (inclusive gestor que é funcionário); o funcionário consulta os próprios dados.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/identity/EmployeeInvitationAccepted.java
  - backend/src/main/java/br/com/easyescala/workforce/service/EmployeeInvitationListener.java
  - backend/src/main/java/br/com/easyescala/workforce/web/v1/MeControllerV1.java + MyEmployeeV1.java
  - backend/src/test/java/br/com/easyescala/workforce/EmployeeInvitationIT.java
  - backend/src/test/java/br/com/easyescala/workforce/MyEmployeeIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/identity/InvitationService.java (+ `inviteEmployee`, `revokeForEmployee`, consulta do status por funcionário)
  - backend/src/main/java/br/com/easyescala/identity/service/InvitationGuard.java
  - backend/src/main/java/br/com/easyescala/identity/service/InvitationTransactions.java
  - backend/src/main/java/br/com/easyescala/workforce/service/EmployeeService.java (convite, `sendInvitation`, troca de e-mail revoga, `appAccess`)
  - backend/src/main/java/br/com/easyescala/workforce/web/v1/EmployeeControllerV1.java
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. `POST /employees/{id}/invitation` (cria ou reenvia) e `DELETE` (revoga): só funcionário não desligado, com e-mail, setor atual no escopo; `422 employee-without-email`, `employee-dismissed`, `409 already-linked`.
2. `sendInvitation: true` no cadastro dispara o convite depois de criar.
3. Aceite `EMPLOYEE`: cria a membership `EMPLOYEE`, **ou** não cria nada se a pessoa já é admin/gestor da empresa; publica `EmployeeInvitationAccepted(companyId, employeeId, userId)`; `workforce` grava `employees.user_id` no mesmo `@EventListener` síncrono.
4. Trocar o e-mail com convite pendente revoga o convite (RF-29); `appAccess` (`NONE|INVITED|ACTIVE|INACTIVE`) na lista e no detalhe.
5. `GET /api/v1/me/employee`: funcionário por `user_id` na empresa ativa; 404 se não houver.
6. O job da tarefa 10 passa a ter usuários ligados de verdade: completar o cenário de sessão se ficou pendente.

## Testes

- [ ] EmployeeInvitationIT: convite → aceite (conta nova) → login → `me/employee` 200; gestor que é funcionário aceita sem nova membership e acessa as duas coisas; funcionário sem e-mail 422; desligado 422; troca de e-mail revoga; admissão futura pode ser convidado
- [ ] MyEmployeeIT: funcionário vê só os próprios dados; admin sem cadastro → 404; funcionário em `/employees/**` → 403 e em outro id → 404
- [ ] Isolamento: gestor de A convidando funcionário de B → 404

## Critérios de pronto

- [ ] RF-28 a RF-31 atendidos
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

O `identity` não importa nada do `workforce`: só publica o evento com ids. O token continua nascendo no `InvitationMailer`.
