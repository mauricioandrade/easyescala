# Tarefa 3: company: CRUD e arquivamento de unidades e setores

| Campo | Valor |
|---|---|
| Depende de | 2 |
| Paralelizável | sim (com 4) |
| Requisitos | RF-01, RF-02, RF-03, RF-04, RF-32 |
| Techspec | seções 4, 5 (Estrutura), 8 |

## Objetivo

O admin cria, edita, arquiva e reativa unidades e setores pela API; arquivar um setor publica `DepartmentArchived`.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/company/service/EstablishmentService.java
  - backend/src/main/java/br/com/easyescala/company/service/DepartmentService.java
  - backend/src/main/java/br/com/easyescala/company/DepartmentArchived.java
  - backend/src/main/java/br/com/easyescala/company/web/v1/ (EstablishmentControllerV1, DepartmentControllerV1, DTOs V1)
  - backend/src/test/java/br/com/easyescala/company/web/v1/EstablishmentControllerIT.java
  - backend/src/test/java/br/com/easyescala/company/web/v1/DepartmentControllerIT.java
  - backend/src/test/java/br/com/easyescala/company/StructureArchiveIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/identity/web/SecurityConfig.java (rotas de estrutura: escrita só admin; `GET /departments` admin e gestor)
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. Endpoints da techspec §5 (Estrutura), com `companyId` sempre do `AccessScope`.
2. Nome repetido → `409 establishment-name-taken`/`department-name-taken` (traduzir a violação do índice único ou checar antes).
3. Arquivar setor: recusa com `422 department-has-active-employees` (contagem vinda de `DepartmentUsage`) e `422 last-active-department`; publica `DepartmentArchived(companyId, departmentId)`.
4. Arquivar unidade: soma `DepartmentUsage` dos setores; recusa `last-active-establishment`; arquiva os setores junto (um evento por setor). Reativar unidade não reativa setores.
5. Criar/reativar setor em unidade arquivada → `422 establishment-archived`.
6. `GET /departments`: ativos; para o gestor, só `departmentIds` do escopo (até a tarefa 4 o gestor não tem escopo: lista vazia).
7. Auditoria `establishment.*`/`department.*`.

## Testes

- [x] EstablishmentControllerIT: criar, editar, nome repetido (maiúsculas diferentes), UF inválida, lista ativos/arquivados com setores
- [x] DepartmentControllerIT: criar, nome repetido na mesma unidade (outra unidade aceita), unidade arquivada
- [x] StructureArchiveIT: último setor/unidade ativo recusado; arquivar unidade arquiva setores; reativar; `DepartmentUsage` falso > 0 recusa com a contagem
- [x] Isolamento: admin da empresa A em unidade/setor de B → 404; gestor (membership MANAGER) em escrita de estrutura → 403
- [x] Empresa `SUSPENDED`: POST de unidade → 403 `subscription-suspended`

## Critérios de pronto

- [x] RF-01 a RF-04 atendidos (critérios de aceitação do PRD)
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Referência de controller/DTO: `identity/web/v1/InvitationControllerV1`. Sem `ETag` aqui (techspec §7): `@Version` + 409 em conflito.

**Feito (2026-12-22), notas para as próximas tarefas:**
- Serviços públicos em `company/service`: `EstablishmentService` (list/create/update), `DepartmentService` (create/rename), `StructureArchiver` (archive/reactivate de unidade e setor). Arquivar/reativar algo que já está no estado pedido é idempotente (200).
- `DepartmentArchived(companyId, departmentId)` é publicado por `StructureArchiveSupport.archive` (um por setor, inclusive quando a unidade é arquivada). A tarefa 4 ouve com `@EventListener` síncrono.
- Arquivar unidade também é recusado com `last-active-department` se os setores dela forem os últimos ativos da empresa.
- `GET /api/v1/departments` já filtra pelo `AccessScope` (`allDepartments()` ou `departmentIds`). Até a tarefa 4, o gestor recebe lista vazia.
- Suporte de teste novo: `support/StructureApi` (criar unidade/setor e achar os padrão pela API). `BillingTestSupport` agora é público.
