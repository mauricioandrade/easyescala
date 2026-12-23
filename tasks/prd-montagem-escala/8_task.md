# Tarefa 8: scheduling: núcleo do motor, horas planejadas e regras que bloqueiam

| Campo | Valor |
|---|---|
| Depende de | 1 |
| Paralelizável | sim (com 5, 6, 17) |
| Requisitos | RF-03, RF-13, RF-15, RF-16, RF-17, RF-18, RF-20 |
| Techspec | seção 3 (Motor de regras) |

## Objetivo

Domínio puro com dias da escala, horas planejadas, contexto, violações, o `RuleEngine` e as 3 regras que bloqueiam.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/scheduling/domain/ (DayAssignment, DayKind, WorkSegment, BreakTime, EffectiveRules, ScheduleContext, PlannedHours, Violation, Severity, RuleCode, ViolationKey, KnownWarning)
  - backend/src/main/java/br/com/easyescala/scheduling/domain/rule/ (ScheduleRule, RuleEngine, OverlapRule, OutsideEmploymentRule, WorkOnAbsenceRule)
  - backend/src/test/java/br/com/easyescala/scheduling/domain/PlannedHoursTest.java
  - backend/src/test/java/br/com/easyescala/scheduling/domain/rule/ (RuleEngineTest, OverlapRuleTest, OutsideEmploymentRuleTest, WorkOnAbsenceRuleTest)
  - backend/src/test/java/br/com/easyescala/scheduling/domain/ScheduleFixtures.java (montagem de contexto para os testes de regra)
- **Alterar:** —
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `EffectiveRules` é um record com os parâmetros do `LaborPolicyView` por data (sem depender do `company`: o adaptador converte na tarefa 13).
2. `PlannedHours`: minutos trabalhados por dia (períodos − intervalo), por semana (início configurável) e no mês; minutos noturnos com hora reduzida pelos parâmetros da data.
3. `ScheduleContext`: dias do mês + 6 dias anteriores, feriados, `EffectiveRules` por data, cobertura, configurações, avisos conhecidos, dias travados.
4. `Violation(code, severity, employeeId?, dates, facts, legalSource, known)` + `ViolationKey` (hash estável).
5. `RuleEngine`: roda as regras registradas e marca `known`.
6. Regras bloqueantes da techspec §3.

## Testes

- [ ] PlannedHoursTest: 06:00–13:00 com 1 h = 6 h; 22:00–05:00 = 8 h noturnas; turno que atravessa a meia-noite conta no dia em que começa
- [ ] RuleEngineTest: aviso conhecido marcado só para os funcionários do aviso; cobertura nunca conhecida
- [ ] Regras bloqueantes: casos positivos e negativos, tabelados

## Critérios de pronto

- [ ] Sem Spring, JPA ou Jackson no `domain`
- [ ] Testes rodam sem contexto Spring
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Tabelar com `@ParameterizedTest`. A fonte (`legalSource`) vem de `EffectiveRules.sourceOf(code)`.
