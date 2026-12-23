# Tarefa 9: scheduling: regras de descanso (interjornada, 6 dias, 2 repousos)

| Campo | Valor |
|---|---|
| Depende de | 8 |
| Paralelizável | sim (com 10, 11, 12) |
| Requisitos | RF-19, RF-21, RF-22, RF-23 |
| Techspec | seção 3 (Motor de regras) |

## Objetivo

As regras `INTER_SHIFT_REST`, `CONSECUTIVE_WORK_DAYS` e `WEEKLY_REST` avisam conforme a lei de cada data, inclusive na virada do mês.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/scheduling/domain/rule/ (InterShiftRestRule, ConsecutiveWorkDaysRule, WeeklyRestRule)
  - backend/src/test/java/br/com/easyescala/scheduling/domain/rule/ (InterShiftRestRuleTest, ConsecutiveWorkDaysRuleTest, WeeklyRestRuleTest)
- **Alterar:** —
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Interjornada: do fim do último período ao início do próximo; `facts` com horas de descanso, fim e início.
2. 6 dias seguidos: sequência de dias com trabalho, usando os 6 dias anteriores do contexto.
3. 2 repousos: por semana da escala (início configurável); semana parcial no começo do mês usa os dias anteriores; `minWeeklyRestDays` da data (1 antes de 16/12/2026).

## Testes

- [ ] Interjornada: sáb 21:00 → dom 06:00 = 9 h avisa; 11 h exatas não avisa; virada de 31/01 → 01/02
- [ ] 6 dias: 6 não avisa, 7 avisa; sequência que começa no mês anterior
- [ ] Repousos: semana com 1 folga avisa; semana sábado–sexta; transição 15→16/12/2026

## Critérios de pronto

- [ ] RF-21 a RF-23 atendidos
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Usar `ScheduleFixtures` da tarefa 8.
