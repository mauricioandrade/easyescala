# Tarefa 4: scheduling: esqueleto hexagonal, V12, configurações gerais e turnos

| Campo | Valor |
|---|---|
| Depende de | — |
| Paralelizável | sim (com 1, 2, 3) |
| Requisitos | RF-01, RF-02, RF-03, RF-37, RF-38 |
| Techspec | seções 3 (Pacotes), 4, 5 (Configuração) e 8 |

## Objetivo

O módulo `scheduling` existe com a estrutura hexagonal, as tabelas de configuração e as rotas de configurações gerais e de turnos.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V12__create_schedule_configuration.sql
  - backend/src/main/java/br/com/easyescala/scheduling/domain/ (Shift, ShiftTimes, BreakSlots, ScheduleSettings)
  - backend/src/main/java/br/com/easyescala/scheduling/application/port/in|out/ (ManageShiftsUseCase, ManageSettingsUseCase, ShiftRepositoryPort, SettingsRepositoryPort, AuditPort)
  - backend/src/main/java/br/com/easyescala/scheduling/application/service/
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/ (ShiftControllerV1, ScheduleSettingsControllerV1, DTOs)
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/out/persistence/
  - backend/src/test/java/br/com/easyescala/scheduling/domain/ShiftTimesTest.java
  - backend/src/test/java/br/com/easyescala/scheduling/ShiftIT.java
  - backend/src/test/java/br/com/easyescala/scheduling/ScheduleSettingsIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/identity/web/SecurityConfig.java
  - .agents/rules/folder-structure.md ("schedule assignments" vai para `scheduling`)
  - backend/src/test/java/br/com/easyescala/company/RlsIT.java (ou um `SchedulingRlsIT` novo)
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `V12`: `schedule_settings`, `shifts`, `shift_break_slots`, `schedule_patterns`, `schedule_pattern_positions` e `coverage_requirements` (techspec §4), com RLS.
2. Domínio: `ShiftTimes` (fim ≤ início = termina no dia seguinte; fim = início é inválido), horário de domingo/feriado opcional, `BreakSlots`.
3. Rotas `GET/PUT /api/v1/schedule-settings` (`ETag`) e `/api/v1/shifts` (lista por status, criar, editar com `If-Match`, arquivar e reativar), com os erros da techspec §5.
4. `SecurityConfig`: `GET` de shifts, schedule-patterns, schedule-settings e coverage-requirements para admin e gestor, escrita só admin; `schedules/**` e `known-warnings/**` para admin e gestor.
5. Auditoria `shift.*` e `schedule-settings.updated`.

## Testes

- [x] ShiftTimesTest: 22:00–06:00 termina no dia seguinte; 06:00–06:00 inválido; variante de domingo
- [x] ShiftIT: CRUD, código repetido → 409, `ETag` 412/428, arquivar e reativar, gestor lê e não escreve (404)
- [x] ScheduleSettingsIT: padrão segunda-feira e não comércio sem linha salva; salvar sábado + comércio
- [x] RLS das tabelas novas

## Critérios de pronto

- [x] `domain` e `application/port` sem imports de Spring, JPA ou Jackson
- [x] `ModularityTest` verde
- [x] `V12` criada e não aplicada no banco local
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

- Horários de turno (`start_time`, `end_time`, domingo, faixas de café): **não use coluna `time` com `LocalTime`**. O `hibernate.jdbc.time_zone: UTC` desloca o valor (22:00 vira 19:00). Use `int` com o minuto do dia (0–1439), como `night_start_minute` no `V10` (tarefa 1), e converta para `LocalTime` no adaptador.
- Referência de CRUD com arquivamento: `company/service/EstablishmentService` e `StructureArchiver`. As tabelas de padrões e cobertura nascem aqui; o código delas vem nas tarefas 5 e 6.
- Feito:
  - Faixas de café ficaram numa coluna `break_slot_minutes int[]` em `shifts`, e não na tabela `shift_break_slots`, porque uma tabela filha exigiria `company_id` para o RLS. Techspec §4 atualizada.
  - A API manda os horários como texto `HH:mm`: o Jackson 3 serializa `LocalTime` como `HH:mm:ss`. Os DTOs de padrão e grade devem seguir o mesmo formato.
  - Erros de domínio saem de `ScheduleDataException(type, field, message)` e o `SchedulingProblemHandler` os converte em 422 com `errors[{field, message}]`.
  - `ScheduleSettings` e `Shift` levam `version`. Configurações nunca salvas usam a versão 0: o `PUT` com `If-Match: "0"` cria a linha com versão 1. Esse adaptador usa `JdbcClient`.
  - Testes extras: `ShiftAccessIT` (gestor e outra empresa) e `SchedulingRlsIT`.
