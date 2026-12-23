# Tarefa 5: identity: gestores (lista com setores, editar setores) e regras por papel

| Campo | Valor |
|---|---|
| Depende de | 4 |
| Paralelizável | sim (com 6) |
| Requisitos | RF-24, RF-27 |
| Techspec | seções 5 (Gestores), 8 (Autorização) |

## Objetivo

O admin lista gestores com os seus setores, troca os setores de um gestor e desativa/reativa; o `SecurityConfig` aplica as regras por papel das rotas novas.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/identity/web/v1/UpdateMemberDepartmentsRequestV1.java
  - backend/src/test/java/br/com/easyescala/identity/member/ManagerAdminIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/identity/service/MemberService.java (+ `changeDepartments`)
  - backend/src/main/java/br/com/easyescala/identity/service/MemberView.java
  - backend/src/main/java/br/com/easyescala/identity/web/v1/MemberControllerV1.java
  - backend/src/main/java/br/com/easyescala/identity/web/v1/MemberV1.java
  - backend/src/main/java/br/com/easyescala/identity/web/SecurityConfig.java (`/employees/**` admin+gestor, `/me/**` todos, `GET /subscription` admin+gestor)
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. `GET /api/v1/members?role=MANAGER` devolve `departments[{id,name}]` (nomes via `DepartmentDirectory`).
2. `PUT /api/v1/members/{id}/departments` (≥1 setor ativo; membro não gestor → `422 not-a-manager`); grava de/para na auditoria `manager.scope-changed`.
3. Desativar gestor usa o fluxo existente (derruba a sessão, revoga convites que ele enviou).
4. Regras de rota da techspec §8 no `SecurityConfig` (o workforce ainda não tem controllers; os matchers já ficam prontos).

## Testes

- [x] ManagerAdminIT: lista com setores; troca de setores vale na próxima requisição do gestor; setor arquivado/de outra empresa → 404; admin como alvo → 422; desativar gestor derruba a sessão
- [x] Isolamento: gestor em `/members/**` e `/invitations/**` → 403; admin de outra empresa → 404

## Critérios de pronto

- [x] RF-24 atendido; RF-27 no backend para identity/estrutura
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Referência: `MemberDeactivationIT`, `MemberIsolationIT`.

**Feito (2026-12-22), notas para as próximas tarefas:**
- `MemberV1.departments[{id,name}]` (vazio para admin); montado por `identity/service/MemberViews` (usuário + setores ativos do escopo).
- `PUT /api/v1/members/{id}/departments` → `ManagerScopeService.changeDepartments`; audita `manager.scope-changed` com `from`/`to` (ids).
- `SecurityConfig` já libera `/api/v1/employees/**` para admin e gestor, `/api/v1/me/**` para os três papéis e `GET /api/v1/subscription` para admin e gestor (o controller da assinatura não foi testado com gestor ainda: tarefa 8).
