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

- [x] PlannedHoursTest: 06:00–13:00 com 1 h = 6 h; 22:00–05:00 = 8 h noturnas; turno que atravessa a meia-noite conta no dia em que começa
- [x] RuleEngineTest: aviso conhecido marcado só para os funcionários do aviso; cobertura nunca conhecida
- [x] Regras bloqueantes: casos positivos e negativos, tabelados

## Critérios de pronto

- [x] Sem Spring, JPA ou Jackson no `domain`
- [x] Testes rodam sem contexto Spring
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Tabelar com `@ParameterizedTest`. A fonte (`legalSource`) vem de `EffectiveRules.sourceOf(code)`.
- Feito: tipos do contexto que as próximas tarefas usam:
  - `ScheduleContext(month, days, StaffWindow, LegalCalendar, ScheduleSetup, knownWarnings, priorKinds)`.
  - `StaffWindow`: dias permitidos e dias em 12x36 por funcionário.
  - `LegalCalendar`: feriados, `rulesOn(date)` e `dayType(date)`.
  - `ScheduleSetup`: configurações, turnos e cobertura.
  - `priorKinds` guarda o tipo do dia antes da edição, para a `WorkOnAbsenceRule`.
  - `EffectiveRules` espelha o `LaborRuleParameters`, sem depender do `company`; o adaptador converte na tarefa 13.
  - Fatos de data/hora vão como texto ISO.
  - Horas noturnas contam os períodos inteiros, sem descontar o intervalo, porque o café nem sempre tem horário definido.
  - Para os testes de regra: `ScheduleFixtures` (`work`, `off`, `day`, `rules(...)`) e `ContextBuilder`.
  - As 3 regras bloqueantes ficaram num só `BlockingRulesTest`.
