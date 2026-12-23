# Tarefa 14: scheduling: editar dias em lote

| Campo | Valor |
|---|---|
| Depende de | 13 |
| Paralelizável | sim (com 15, 16, 21) |
| Requisitos | RF-12, RF-16, RF-17, RF-29 |
| Techspec | seções 3 (Concorrência e grade) e 5 |

## Objetivo

`PATCH` dos dias aplica mudanças em lote, desfaz o que for impossível e devolve a grade recalculada.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/scheduling/application/ (EditScheduleUseCase, serviço)
  - backend/src/test/java/br/com/easyescala/scheduling/ScheduleEditIT.java
  - backend/src/test/java/br/com/easyescala/scheduling/ScheduleEditPerformanceIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/ScheduleControllerV1.java
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `PATCH .../days` com `If-Match`: turno, folga, folga de feriado, férias, atestado, outro afastamento e horário de café.
2. Dia travado → `422 day-locked`; escala publicada → `409 schedule-published`; lote > 2.000 → 400.
3. Se surgir violação BLOCKING nas células alteradas → rollback e `422 blocking-violation` com as violações.

## Testes

- [ ] ScheduleEditIT: aplicar folga em 3 dias; férias → turno recusado; desligado no dia 20 → turno no 22 recusado; aviso grave salva; 412 com ETag velho
- [ ] ScheduleEditPerformanceIT: 50 funcionários × 31 dias, `PATCH` em menos de 1 s (medir com folga para a CI)

## Critérios de pronto

- [ ] RF-12, RF-16 e RF-17 atendidos
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Para trocar uma ausência por turno, o dia precisa antes virar folga (regra do PRD, RF-16).
