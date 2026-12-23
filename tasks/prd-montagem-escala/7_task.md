# Tarefa 7: scheduling: V13 e atribuição de padrão ao funcionário

| Campo | Valor |
|---|---|
| Depende de | 3, 5 |
| Paralelizável | não |
| Requisitos | RF-06, RF-14, RF-36 |
| Techspec | seções 3, 4 e 5 (Atribuição) |

## Objetivo

Admin e gestor (no escopo) atribuem um padrão ao funcionário com âncora, vigência e ajustes de posição; a atribuição anterior fecha na véspera.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V13__create_pattern_assignments.sql
  - backend/src/main/java/br/com/easyescala/scheduling/domain/ (PatternAssignment, PositionOverride)
  - backend/src/main/java/br/com/easyescala/scheduling/application/ (AssignPatternUseCase, AssignmentRepositoryPort, RosterPort, serviço)
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/PatternAssignmentControllerV1.java
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/out/workforce/RosterAdapter.java
  - backend/src/test/java/br/com/easyescala/scheduling/domain/PatternAssignmentTest.java
  - backend/src/test/java/br/com/easyescala/scheduling/PatternAssignmentIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/out/persistence/
  - backend/src/main/java/br/com/easyescala/scheduling/application/service/ (checagem de padrão em uso da tarefa 5)
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `V13`: `pattern_assignments` (exclusão de sobreposição por `daterange`), `pattern_assignment_overrides`, `holiday_balance_openings`, com RLS.
2. Domínio: `codeAt(date)` = ajuste ou posição `floorMod(dias entre âncora e data, N)`; `valid_from` não pode ser no passado.
3. `GET/POST /api/v1/employees/{id}/pattern-assignments`; `RosterPort.findWritable` decide o escopo (404).
4. Padrão em uso não muda de tamanho (`422 pattern-length-locked`).
5. Auditoria `pattern-assignment.created`.

## Testes

- [x] PatternAssignmentTest: âncora antes e depois da data; ajuste só no funcionário; ciclo de 14 dias do posto ancorado no sábado 2027-01-02
- [x] PatternAssignmentIT: atribuir; nova atribuição fecha a anterior na véspera; posição fora do ciclo → 422; gestor de outro setor → 404; padrão em uso com tamanho novo → 422

## Critérios de pronto

- [x] RF-06 atendido
- [x] `V13` criada e não aplicada no banco local
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

A prévia (RF-07) depende do motor e fica na tarefa 16.
- Feito:
  - As posições são contadas a partir de 0, no banco, no domínio e na API (`overrides[].position`).
  - `PatternAssignment.positionOn(date)` faz o papel do `codeAt` da techspec e devolve uma `PatternPosition`. A vigência é um `Validity(from, to)`.
  - Atribuições que ainda não tinham começado na data da nova são **substituídas** (removidas); só a que valia na véspera é encerrada. O evento de auditoria delas continua gravado.
  - Escrita simultânea para o mesmo funcionário cai na exclusão do banco e responde 409 `conflict` (`SqlStates` passou a tratar também o estado `23P01`).
  - A `V13` cria a extensão `btree_gist`, que é confiável: o dono do banco pode criá-la sem ser superusuário.
  - `holiday_balance_openings` só tem a tabela; o código vem na tarefa 16.
  - `AssignmentRepositoryPort.findByEmployees` já busca em lote, para o gerador da tarefa 13.
  - Isolamento (gestor de outro setor e outra empresa) em `PatternAssignmentScopeIT`. Apoio de teste: `PatternApi`.
