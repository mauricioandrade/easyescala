# Tarefa 7: workforce: lista, busca, edição com ETag e sugestão de cargos

| Campo | Valor |
|---|---|
| Depende de | 6 |
| Paralelizável | sim (com 8) |
| Requisitos | RF-10, RF-11, RF-26 |
| Techspec | seção 5 (Funcionários) |

## Objetivo

Admin e gestor listam, buscam e filtram funcionários do escopo e editam os dados com controle de concorrência.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/workforce/web/v1/ (EmployeeSummaryV1, UpdateEmployeeRequestV1)
  - backend/src/test/java/br/com/easyescala/workforce/web/v1/EmployeeSearchIT.java
  - backend/src/test/java/br/com/easyescala/workforce/web/v1/EmployeeUpdateIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/workforce/service/EmployeeService.java
  - backend/src/main/java/br/com/easyescala/workforce/data/ (consultas de busca)
  - backend/src/main/java/br/com/easyescala/workforce/web/v1/EmployeeControllerV1.java
  - backend/src/test/java/br/com/easyescala/workforce/EmployeeScopeIsolationIT.java
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. `GET /api/v1/employees` com `q` (nome sem diferenciar maiúsculas ou dígitos do CPF), `establishmentId`, `departmentId`, `status=CURRENT|DISMISSED` (padrão `CURRENT`), paginação; CPF mascarado; `appAccess` = `NONE` por enquanto.
2. Filtro de escopo na consulta (setor atual ou pendente em `departmentIds`), com subconsulta para o setor atual.
3. `PUT /api/v1/employees/{id}` com `If-Match` (412/428): dados + data de admissão do vínculo atual (`422 invalid-admission-date` se depois do desligamento ou antes do vínculo anterior); escrita só com setor atual no escopo.
4. `GET /api/v1/employees/job-titles?q=` (até 20, distintos, da empresa).
5. Auditoria `employee.updated` com os nomes dos campos alterados (sem valores).

## Testes

- [ ] EmployeeSearchIT: busca por parte do nome e do CPF; filtros; desligado só em `DISMISSED`; paginação; 1.000 funcionários abrem em tempo razoável (medir)
- [ ] EmployeeUpdateIT: edição com ETag; 412 com ETag velho; 428 sem If-Match; CPF/e-mail duplicado; aviso de jornada recalculado
- [ ] Isolamento: gestor de A lista e não vê B; edita funcionário de B → 404

## Critérios de pronto

- [ ] RF-10 e RF-11 atendidos
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Referência de ETag: `platform/web/v1/SubscriptionEntityTag`. Antecipar a admissão passa a checar o limite na tarefa 8 (deixe um ponto claro para isso).
