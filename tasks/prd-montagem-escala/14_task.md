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

- [x] ScheduleEditIT: aplicar folga em 3 dias; férias → turno recusado; desligado no dia 20 → turno no 22 recusado; aviso grave salva; 412 com ETag velho
- [x] ScheduleEditPerformanceIT: 50 funcionários × 31 dias, `PATCH` em menos de 1 s (medir com folga para a CI)

## Critérios de pronto

- [x] RF-12, RF-16 e RF-17 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Para trocar uma ausência por turno, o dia precisa antes virar folga (regra do PRD, RF-16).
- Feito:
  - **Validar antes de salvar:** o serviço monta a grade com as mudanças, valida e só então grava. Nada é escrito quando há impossível, então não depende de rollback.
  - **Só os dias mudados são gravados** (`replaceDays`): dias travados que já existiam no banco continuam lá.
  - **Mesmo turno no dia:** mantém o horário salvo, mesmo que o turno tenha sido alterado depois; serve para trocar só o café. Para pegar o horário novo do turno, regere o funcionário ou passe o dia por folga.
  - **Café:** sem `breakStart`, o dia novo vai para a faixa com menos gente, sem mexer no café dos outros. Com `breakStart`, vale qualquer hora dentro do turno.
  - **Turno arquivado:** só é aceito onde já estava (`422 shift-archived`). Dia repetido, fora do mês ou sem turno → `422 invalid-day-change`.
  - **Limitação:** a sobreposição com o dia 1º do mês seguinte só aparece quando se abre o mês seguinte.
  - `ScheduleRefusedException` + `ScheduleRefusedHandlerV1` levam as violações no Problem Details; a tarefa 15 usa o mesmo caminho.
