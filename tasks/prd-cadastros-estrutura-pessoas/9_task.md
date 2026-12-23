# Tarefa 9: workforce: transferências

| Campo | Valor |
|---|---|
| Depende de | 7 |
| Paralelizável | sim (com 12) |
| Requisitos | RF-12, RF-13, RF-14, RF-26 |
| Techspec | seções 3 (Setor atual e pendente), 5 (transfers) |

## Objetivo

Admin e gestor transferem funcionários de setor com data de início, cancelam a transferência futura e veem o histórico; o gestor do destino lê como somente leitura.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/workforce/web/v1/ (TransferRequestV1, AssignmentV1, EmploymentV1)
  - backend/src/test/java/br/com/easyescala/workforce/EmployeeTransferIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/workforce/service/EmployeeService.java (ou `EmployeeTransferService` novo, se passar do tamanho)
  - backend/src/main/java/br/com/easyescala/workforce/web/v1/EmployeeControllerV1.java
  - backend/src/main/java/br/com/easyescala/workforce/web/v1/EmployeeDetailV1.java (+ `pendingTransfer`, `history`, `readOnly`)
  - backend/src/test/java/br/com/easyescala/workforce/EmployeeScopeIsolationIT.java
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. `POST /employees/{id}/transfers` com `If-Match`: destino ativo e no escopo de quem chama (gestor: só entre os seus); `startDate ≥ hoje` (`422 transfer-date-in-past`); `422 transfer-pending`, `same-department`, `employee-dismissed`. Com admissão futura e `startDate` = admissão, troca o setor inicial.
2. `DELETE /employees/{id}/transfers/pending` marca `cancelled_at/by`.
3. Detalhe com `history.assignments` e `history.employments` em ordem cronológica e `readOnly` para o gestor que só enxerga pelo setor pendente.
4. Auditoria `employee.transferred` / `employee.transfer-cancelled`.

## Testes

- [x] EmployeeTransferIT: transferência para amanhã (hoje em A, amanhã em B, com MutableClock); data no passado 422; cancelar futura; transferência hoje muda na hora; histórico
- [x] Isolamento: gestor de A e B transferindo para C → 404; gestor do destino com transferência futura lê com `readOnly: true` e recebe 404 ao editar/transferir; gestor de C sem relação → 404

## Critérios de pronto

- [x] RF-12 a RF-14 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Classes com mais de ~100 linhas: dividir (o review da Fundação cobrou isso).

- Serviço novo `EmployeeTransferService` e controller `EmployeeTransferControllerV1` (o `EmployeeControllerV1` e o `EmployeeService` ficariam grandes). Regras puras em `TransferRules`.
- Transferência com início igual ao do setor atual (admissão futura, ou admitido hoje e transferido hoje) cancela a atribuição atual (`cancelled_at`) e cria a nova na mesma data, para o histórico de auditoria não se perder.
- Erro extra `422 transfer-before-admission`: início entre hoje e uma admissão futura. Não estava na techspec; avisar o usuário.
- Transferência depois de um desligamento marcado → `422 employee-dismissed`; no próprio dia do desligamento é aceita.
- `DELETE /transfers/pending` sem transferência pendente → 404.
- `AssignmentV1`/`EmploymentV1` já existiam dentro de `EmployeeHistoryV1` (tarefa 6); não foram criados à parte.
- Isolamento em `EmployeeTransferScopeIT` (o `EmployeeScopeIsolationIT` já estava perto de 100 linhas).
