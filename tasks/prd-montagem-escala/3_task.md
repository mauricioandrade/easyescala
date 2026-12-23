# Tarefa 3: workforce: EmployeeRoster (quem está no setor em cada dia)

| Campo | Valor |
|---|---|
| Depende de | — |
| Paralelizável | sim (com 1, 2, 4) |
| Requisitos | RF-10, RF-36 |
| Techspec | seções 2, 3 (Gerador) e 7 |

## Objetivo

API pública do `workforce` que diz, para um setor e um intervalo, quem está nele em cada dia com vínculo, e que verifica se um funcionário é legível ou escrevível pelo escopo.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/workforce/EmployeeRoster.java
  - backend/src/main/java/br/com/easyescala/workforce/RosterEntry.java
  - backend/src/test/java/br/com/easyescala/workforce/EmployeeRosterIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/workforce/service/EmployeeTimelines.java (se precisar expor algo)
  - backend/src/main/java/br/com/easyescala/workforce/data/DepartmentAssignmentRepository.java
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `EmployeeRoster.forDepartment(scope, departmentId, from, to)` → `List<RosterEntry(employeeId, name, jobTitle, Set<LocalDate> days)>`, com os dias no setor ∩ vínculo, ordenado por nome.
2. `EmployeeRoster.findWritable(scope, employeeId)` / `findReadable` → `Optional<RosterEmployee(employeeId, name, currentDepartmentId)>` reaproveitando `requireWritable`/`requireReadable`.
3. Consultas em lote (sem N+1).

## Testes

- [ ] EmployeeRosterIT: admitido no dia 15 → dias 15–31; desligado no dia 20 → até 20; transferido do setor A para o B no dia 10 → A: 1–9, B: 10–31; sem funcionários → lista vazia; gestor de outro setor → `findWritable` vazio

## Critérios de pronto

- [ ] Nenhuma classe do `workforce` fora da raiz é usada por outro módulo
- [ ] `ModularityTest` verde
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Javadoc nas classes da raiz (API pública do módulo). A transferência no meio do mês aparece nos dois setores, cada um só com os seus dias (questão em aberto do PRD, proposta aceita na techspec).
