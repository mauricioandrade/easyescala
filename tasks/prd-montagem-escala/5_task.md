# Tarefa 5: scheduling: padrões de escala e modelos prontos

| Campo | Valor |
|---|---|
| Depende de | 4 |
| Paralelizável | sim (com 6, 8, 17) |
| Requisitos | RF-04, RF-05 |
| Techspec | seções 3 e 5 (Configuração) |

## Objetivo

Admin cadastra padrões como ciclos de turnos e folgas, a partir de modelos prontos ou do zero.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/scheduling/domain/ (SchedulePattern, PatternPosition, PatternTemplates)
  - backend/src/main/java/br/com/easyescala/scheduling/application/ (ManagePatternsUseCase, PatternRepositoryPort, serviço)
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/PatternControllerV1.java (+ DTOs)
  - backend/src/test/java/br/com/easyescala/scheduling/domain/PatternTemplatesTest.java
  - backend/src/test/java/br/com/easyescala/scheduling/PatternIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/out/persistence/
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Domínio: ciclo de 1 a 56 posições (turno ou folga), flag `twelveByThirtySix`.
2. Modelos: 5x2, 12x36 (com `twelveByThirtySix`), 4x2, 4x3, 24x48, 24x72, 12x60, 12x72 como posições `WORK`/`REST`; sem 6x1.
3. Rotas `/api/v1/schedule-patterns` (lista, criar, editar com `If-Match`, arquivar, reativar) e `/templates`.
4. `422 pattern-length-locked` ao mudar o tamanho de um padrão em uso (verificar pela tabela `pattern_assignments` quando existir; nesta tarefa, deixar a porta preparada e retornar "não usado").

## Testes

- [x] PatternTemplatesTest: 12x36 tem 2 posições; 5x2 tem 7; não há 6x1
- [x] PatternIT: criar com turnos; turno arquivado → 422; nome repetido → 409; gestor não escreve

## Critérios de pronto

- [x] RF-04 e RF-05 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

A checagem de "padrão em uso" é completada na tarefa 7 (atribuições).
- Feito:
  - As posições do padrão são gravadas por JDBC (`PatternPositionsJdbc`), porque a tabela filha tem `company_id` para o RLS.
  - Como mudar só as posições não altera a linha do padrão, a versão sobe com `OPTIMISTIC_FORCE_INCREMENT`.
  - `PatternUsageAdapter.isInUse` devolve sempre `false`; a tarefa 7 deve consultar `pattern_assignments`.
  - Turno inexistente ou de outra empresa no padrão → 404; turno arquivado → 422 `shift-archived`.
  - Filtro de status compartilhado: `StatusFilter`, renomeado de `ShiftStatusFilter`.
  - **Resolvido em 23/12/2026:** fim igual ao início passou a valer como turno de 24 h (`V15`), e os modelos 24x48 e 24x72 mostram que dependem de acordo ou convenção coletiva (`requiresAgreement`). Antes: os modelos 24x48 e 24x72 pedem um turno de 24 h, mas o RF-02 recusa turno com fim igual ao início. Por enquanto o modelo aparece e o admin escolhe os turnos.
  - O 12x72 é um ciclo de 7 dias com 2 dias de trabalho em turnos diferentes (dia e noite), para dar 72 h de descanso.
