# Tarefa 11: scheduling: domingo, feriado sem folga, cobertura e café

| Campo | Valor |
|---|---|
| Depende de | 8 |
| Paralelizável | sim (com 9, 10, 12) |
| Requisitos | RF-26, RF-27, RF-28, RF-30 |
| Techspec | seção 3 (Motor de regras) |

## Objetivo

As regras `SUNDAY_OFF`, `HOLIDAY_COMPENSATION`, `COVERAGE` e `BREAK_COVERAGE` avisam com a severidade certa.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/scheduling/domain/rule/ (SundayOffRule, HolidayCompensationRule, CoverageRule, BreakCoverageRule)
  - backend/src/test/java/br/com/easyescala/scheduling/domain/rule/ (SundayOffRuleTest, HolidayCompensationRuleTest, CoverageRuleTest, BreakCoverageRuleTest)
- **Alterar:** —
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Domingo: semanas seguidas sem domingo de folga; comércio → LEGAL_WARNING após 3; demais → ADVISORY após 4; 12x36 → sempre ADVISORY.
2. Feriado: trabalhado sem `HOLIDAY_OFF` na mesma semana da escala → LEGAL_WARNING; na 12x36 com feriado compensado, nada.
3. Cobertura: escalados no turno e dia < mínimo do `DayType` → ADVISORY, sem funcionário.
4. Café: por horário de café, escalados − em café < mínimo → ADVISORY.

## Testes

- [x] Domingo: comércio 3 semanas avisa grave; não comércio só atenção após 4; 12x36 atenção
- [x] Feriado: quarta trabalhada sem folga avisa; folga na sexta da mesma semana não; feriado na folga nada; 12x36 nada
- [x] Cobertura: domingo com 1 no M e mínimo 2 avisa "falta 1"
- [x] Café: 2 escalados, mínimo 2, os dois às 09:00 avisa

## Critérios de pronto

- [x] RF-26, RF-27 (aviso), RF-28 e RF-30 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Precisa da flag `twelveByThirtySix` por funcionário no contexto (vem da atribuição vigente na data).
- Feito:
  - Domingo: o aviso sai quando a sequência de domingos trabalhados **chega** ao limite (3 no comércio, 4 nos demais), como pedem o RF-26 e a lei ("1 a cada 3 semanas"); a tabela da techspec dizia "> 3".
  - **Para a tarefa 13:** o contexto traz só os 6 dias anteriores, ou seja, no máximo 1 domingo do mês passado. Uma sequência maior que cruza a virada do mês só é vista se o `ScheduleContextLoader` trouxer também os domingos anteriores (e as regras dessas datas); a `SundayOffRule` já aceita dias extras.
  - Feriado: cada feriado trabalhado precisa da sua própria `HOLIDAY_OFF` na semana (15 e 20/11 podem cair juntos).
  - `ShiftStaffing.of(context)` dá escalados, mínimo, faltantes e quem segue trabalhando em cada horário de café; a grade da tarefa 13 deve reaproveitar.
  - A chave da violação sem funcionário usa os fatos (turno, horário), para dois turnos do mesmo dia não terem a mesma chave.
