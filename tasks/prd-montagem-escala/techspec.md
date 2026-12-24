# Techspec: Montagem da escala

| Campo | Valor |
|---|---|
| PRD | `tasks/prd-montagem-escala/prd.md` |
| Status | Aprovada |
| Data | 2026-12-22 |

## 1. Resumo técnico

O módulo `scheduling` nasce nesta entrega, **hexagonal** como manda a `folder-structure.md`. O núcleo é Java puro e reúne:
- turnos e padrões;
- a atribuição de padrão ao funcionário;
- o gerador de rascunho e a distribuição do café;
- o motor de regras: uma `ScheduleRule` por regra, que produz `Violation`;
- a publicação.

A persistência e a web ficam em adaptadores. O `company` ganha os feriados (nacionais numa tabela global e locais por unidade). A `labor_policies` ganha os demais parâmetros legais com vigência: interjornada, dias seguidos, repousos, intervalo, domingo e hora noturna. O `workforce` expõe uma API pública com quem está em cada setor em cada dia (`EmployeeRoster`).

A grade fala com o backend a cada mudança: o `PATCH` dos dias devolve a grade inteira recalculada, com totais, cobertura e violações. O frontend não implementa regra trabalhista nenhuma. A concorrência usa um `ETag` por escala.

## 2. Análise do código atual

- **Módulos afetados:**
  - `company`: `LaborPolicyProvider`/`LaborPolicyView` ganham campos; nasce `HolidayCalendar` (API pública) com `data/` e `web/v1/` de feriados. `DepartmentDirectory` já dá setor → unidade.
  - `workforce`: nova API pública na raiz, `EmployeeRoster`. Ela reaproveita `service/EmployeeTimelines` (períodos de vínculo e postagens por setor) e `requireReadable`/`requireWritable` (escopo do gestor).
  - `identity`: `web/SecurityConfig` ganha as rotas novas.
  - `scheduling`: novo.
  - Frontend: `AppRoutes`, `lazyViews`, `utils/navItems`, `views/EmployeeDetailView` (cartão de padrão); telas novas.
  - `.agents/rules/folder-structure.md`: "schedule assignments" passa de `workforce` para `scheduling` (decisão de 22/12/2026).
- **Código parecido para seguir como referência:**
  - CRUD com arquivamento, `ETag` e auditoria: `company/service/EstablishmentService`, `StructureArchiver`, `company/web/v1/EstablishmentControllerV1`, `shared/web/EntityTag`.
  - Tabela global de leitura (sem RLS, só `SELECT` para o papel da app): `labor_policies` em `V7`.
  - Tabelas de tenant com RLS: `V9__create_workforce.sql`.
  - Escopo do gestor e 404: `workforce/service/EmployeeTimelines.requireWritable`, `EmployeeScopeIsolationIT`.
  - SQL nativo com parâmetros ligados: `workforce/data/EmployeeSearchRepository`.
  - Frontend: `views/StructureView` (lista com abas e diálogos), `components/employee/*Dialog`, `hooks/useEmployeeCommandForm`, `services/employeeCommandService` (`If-Match`), `components/Tabs`, `QueryState`, `ConfirmDialog`.
- **Padrões do projeto que se aplicam:** `AGENTS.md`, `.agents/rules/` (`domain` §3–§5, `api` §7, `java`, `folder-structure` (hexagonal no `scheduling`), `tests`, `code-standards`, `javascript-typescript`, `tests-frontend`) e a skill `react-frontend`.

## 3. Arquitetura

### Módulos e dependências

```mermaid
graph LR
  scheduling --> company
  scheduling --> workforce
  workforce --> company
  workforce --> identity
  workforce --> billing
  identity --> company
```

- `scheduling` usa só APIs públicas:
  - do `company`: `LaborPolicyProvider`, `HolidayCalendar`, `DepartmentDirectory`;
  - do `workforce`: `EmployeeRoster`.
- Nenhum módulo depende do `scheduling` nesta entrega.
- **Na fronteira hexagonal:** os adaptadores de saída do `scheduling` implementam as portas (`LaborRulesPort`, `HolidayPort`, `RosterPort`, `DepartmentPort`, `ScheduleRepositoryPort`...) chamando essas APIs.

### Pacotes do `scheduling`

```text
scheduling/
├── domain/
│   ├── Shift, ShiftTimes, BreakSlots, SchedulePattern, PatternPosition, PatternAssignment, PositionOverride
│   ├── MonthlySchedule (DRAFT/PUBLISHED/SUPERSEDED), DayAssignment, DayKind, WorkSegment, BreakTime
│   ├── EffectiveRules (parâmetros da lei de uma data), ScheduleSettings, CoverageRequirement, DayType
│   ├── Violation, Severity, RuleCode, KnownWarning, PublicationSnapshot
│   ├── ScheduleContext (dias do mês + 6 anteriores, feriados, regras por data, cobertura, configurações)
│   ├── PlannedHours (horas por dia, semana, mês; hora noturna reduzida)
│   ├── rule/       BlockingRules (OverlapRule, OutsideEmploymentRule, WorkOnAbsenceRule), InterShiftRestRule,
│   │               ConsecutiveWorkDaysRule, WeeklyRestRule, WeeklyHoursRule, MonthlyAverageRule,
│   │               IntraShiftBreakRule, SundayOffRule, HolidayCompensationRule, CoverageRule, BreakCoverageRule
│   │               + RuleEngine (roda todas, marca as conhecidas)
│   ├── generator/  CycleGenerator (posição = floorMod(D - âncora, N), ajuste do funcionário), BreakPlanner,
│   │               HolidayQueue (ordem de justiça)
│   └── holiday/    HolidayBalance (saldo derivado)
├── application/
│   ├── port/in/    ManageShiftsUseCase, ManagePatternsUseCase, AssignPatternUseCase, ManageCoverageUseCase,
│   │               ManageSettingsUseCase, GenerateScheduleUseCase, EditScheduleUseCase, PublishScheduleUseCase,
│   │               ViewScheduleUseCase, KnownWarningsUseCase, HolidayBalanceUseCase
│   ├── port/out/   ShiftRepositoryPort, PatternRepositoryPort, AssignmentRepositoryPort, ScheduleRepositoryPort,
│   │               CoverageRepositoryPort, SettingsRepositoryPort, KnownWarningRepositoryPort,
│   │               HolidayBalanceRepositoryPort, LaborRulesPort, HolidayPort, RosterPort, DepartmentPort,
│   │               AuditPort
│   └── service/    implementações dos casos de uso (beans Spring, transações, AccessScope)
└── adapter/
    ├── in/web/v1/  controllers, DTOs e mappers
    └── out/        persistence/ (entidades JPA e repositórios), company/, workforce/, audit/ (adaptadores das portas)
```

`domain` e `application/port` não importam Spring, JPA nem Jackson. O tempo entra por `Clock`. Os limites legais chegam sempre por `EffectiveRules`, resolvido por data através de `LaborRulesPort`.

### Motor de regras

```text
RuleEngine.validate(ScheduleContext) → List<Violation>
Violation(code, severity, employeeId?, dates, facts, legalSource, known)
```

- **Contexto:**
  - os dias do mês do setor e os dias dos 6 dias anteriores dos mesmos funcionários, em qualquer setor (RF-19);
  - os dias dos mesmos funcionários em outras escalas (`ElsewhereDays`): os do mês em outro setor, no caso de transferência, e o dia 1 do mês seguinte, usado só na sobreposição (RF-16). Não entram na grade nem na cobertura;
  - os feriados da unidade;
  - `EffectiveRules` para cada data do intervalo, resolvido uma vez por data distinta;
  - a cobertura do setor, as configurações da empresa e os avisos conhecidos ativos.
- **Execução:**
  - cada regra é independente e recebe o contexto inteiro;
  - uma regra só reporta o problema que tem pelo menos um dia deste mês e deste setor (`ScheduleContext.concerns`);
  - o `RuleEngine` junta as violações e marca `known = true` quando um aviso conhecido ativo tem o mesmo `RuleCode` e inclui o funcionário;
  - violações sem funcionário (cobertura) nunca são conhecidas;
  - violações nunca são persistidas, salvo no snapshot da publicação.
- **Mensagens:** são montadas no frontend a partir de `code` + `facts` (horas, datas, limite, fonte). O backend devolve fatos, não texto. Assim o texto em português fica num lugar só e sem regra: o frontend só formata. O `legalSource` vem da política vigente.

| `RuleCode` | Severidade | Regra (parâmetro de `EffectiveRules`) |
|---|---|---|
| `SHIFT_OVERLAP` | BLOCKING | dois períodos da mesma pessoa se sobrepõem (turno que atravessa a meia-noite contra o dia seguinte) |
| `OUTSIDE_EMPLOYMENT` | BLOCKING | dia de trabalho fora do vínculo ou fora do setor no dia |
| `WORK_ON_ABSENCE` | BLOCKING | trocar diretamente um dia de férias, atestado ou afastamento por turno |
| `INTER_SHIFT_REST` | LEGAL_WARNING | descanso entre o fim de um período e o início do próximo < `minInterShiftRest` (11 h) |
| `CONSECUTIVE_WORK_DAYS` | LEGAL_WARNING | sequência de dias com trabalho > `maxConsecutiveWorkDays` (6) |
| `DAILY_HOURS` | LEGAL_WARNING | horas do dia, sem o intervalo > `dailyLimit` (10 h; 12 h na 12x36), RF-24A, `V16` |
| `WEEKLY_REST` | LEGAL_WARNING | semana da escala (início configurável) com folgas < `minWeeklyRestDays` (2; 1 antes de 16/12/2026) |
| `WEEKLY_HOURS` | LEGAL_WARNING | horas da semana > `weeklyHoursLimit` do dia (semana que cruza mudança de lei: limite proporcional por dia) |
| `MONTHLY_AVERAGE` | LEGAL_WARNING | horas do mês ÷ (dias do mês ÷ 7) > limite semanal (média ponderada por dia se o mês cruza mudança de lei); fórmula provisória isolada nesta regra |
| `INTRA_SHIFT_BREAK` | LEGAL_WARNING | jornada > `longShiftThreshold` (6 h) com intervalo fora de [`longBreakMin`, `longBreakMax`] (1–2 h); de `shortShiftThreshold` (4 h) a 6 h com intervalo < `shortBreakMin` (15 min) |
| `SUNDAY_OFF` | LEGAL_WARNING (comércio) / ADVISORY (demais ou 12x36) | semanas seguidas sem domingo de folga > `sundayOffMaxWeeksCommerce` (3) / `sundayOffWeeksOther` (4) |
| `HOLIDAY_COMPENSATION` | LEGAL_WARNING | feriado trabalhado sem `HOLIDAY_OFF` na mesma semana da escala; na 12x36, só se `twelveByThirtySixHolidayCompensated = false` |
| `COVERAGE` | ADVISORY | escalados no turno e dia < cobertura mínima do tipo de dia |
| `BREAK_COVERAGE` | ADVISORY | num horário de café, trabalhando no turno (escalados − em café) < cobertura mínima |

### Gerador (RF-10, RF-11, RF-29)

- **Escopo:** o `RosterPort` dá, para o setor e o mês, cada funcionário e os dias em que ele está no setor e com vínculo. Os outros dias ficam travados, sem `DayAssignment`; a grade mostra o motivo: "antes da admissão", "desligado", "em outro setor".
- **Dia a dia:** para cada dia do funcionário, pega a atribuição vigente na data e calcula `posição = floorMod(dias entre âncora e D, N)`. O valor é o ajuste do funcionário naquela posição ou, se não houver, a posição do padrão: turno ou folga. Funcionário sem atribuição vigente fica com o dia vazio (`UNSET`).
- **Horário:** em domingo e feriado usa o horário de domingo/feriado do turno, se houver. O `DayAssignment` guarda o início e o fim reais (`LocalDateTime` em `America/Sao_Paulo`) num `WorkSegment`. A lista de segmentos já prevê o turno partido futuro (visão §5), mas nesta entrega aceita só 1.
- **Café:** o `BreakPlanner` distribui, por dia e turno, os escalados pelas faixas do turno em rodízio, sempre na faixa com menos gente, desempatando pela ordem das faixas e depois pelo nome. Cada um fica com `breakStart` + a duração do intervalo do turno.
- **Regerar:** remove os dias dos funcionários escolhidos e gera de novo só para eles.

### Feriados, saldo e fila (RF-08, RF-27, RF-31 a RF-33)

- **Feriados:** feriados do dia = nacionais (tabela global) + os locais da unidade do setor.
- **Saldo** (`HolidayBalance`, derivado e nunca guardado):
  - fórmula: abertura informada + feriados trabalhados − dias `HOLIDAY_OFF`, contados a partir da data da abertura, em todas as escalas do funcionário;
  - escala considerada: por setor e mês vale a publicada, se houver; senão, o rascunho;
  - feriado na 12x36 compensado não conta;
  - o histórico mostra cada feriado e cada folga.
- **Fila** (`HolidayQueue`):
  - ordena quem está no setor no feriado: feriados trabalhados no ano (abertura + contados), crescente; depois quem não trabalhou o último feriado; depois o nome;
  - a sugestão por turno pega os primeiros N, com N = cobertura de feriado do turno;
  - "Aplicar" é um `PATCH` comum: os sugeridos recebem o turno e os demais disponíveis no dia ficam de folga.

### Publicação (RF-35)

- **Pedido:** `POST publish` traz `acknowledged`, as chaves das violações que o usuário viu. A chave é um hash estável de `code + employeeId + datas`.
- **Validação no servidor:** recalcula as violações. Se houver aviso grave não conhecido fora de `acknowledged`, responde `409 warnings-not-acknowledged` com a lista. Não publica se houver BLOCKING; na prática, nunca deveria haver.
- **Ao publicar:**
  - status `PUBLISHED`, `published_at`, `published_by`;
  - snapshot JSON das violações ativas (inclusive as conhecidas);
  - auditoria `schedule.published`.
- **Depois:** a escala publicada recusa `PATCH`/`regenerate` com `409 schedule-published`. O modelo já tem `SUPERSEDED` e `version_number` para o próximo PRD.

### Concorrência e grade

- **`ETag`:** cada `MonthlySchedule` tem `version`. `GET`, `generate`, `PATCH`, `regenerate` e `publish` devolvem `ETag`. As escritas exigem `If-Match`; versão velha → `412` (padrão `EntityTag`).
- **Resposta:** o `PATCH` aplica as mudanças em lote, numa transação. Se surgir uma violação BLOCKING ligada às células alteradas, faz rollback e responde `422 blocking-violation` com as violações. Se não, responde `200` com a grade recalculada.

## 4. Modelo de dados

Migrations (criadas por mim; você aplica), uma por tarefa (ajuste do `criar-tasks`):
- `V10__labor_policy_parameters.sql` (company)
- `V11__create_holidays.sql` (company)
- `V12__create_schedule_configuration.sql`
- `V13__create_pattern_assignments.sql`
- `V14__create_monthly_schedules.sql`

Horários do dia são guardados como `int` com o minuto do dia, porque o `hibernate.jdbc.time_zone: UTC` desloca colunas `time` mapeadas como `LocalTime` (achado na tarefa 1). Todas as tabelas de tenant têm `company_id`, RLS (`ENABLE` + `FORCE` + policy pela `app.company_id`, como no `V9`) e `version` onde há `ETag`.

**`labor_policies` (alterada, global):** novas colunas, preenchidas nas 3 vigências existentes.

| Coluna | Tipo | 44 h (até 15/12/2026) | 42 h e 40 h |
|---|---|---|---|
| `min_inter_shift_rest_minutes` | int | 660 | 660 |
| `max_consecutive_work_days` | int | 6 | 6 |
| `min_weekly_rest_days` | int | 1 | 2 |
| `long_shift_threshold_minutes` / `long_break_min_minutes` / `long_break_max_minutes` | int | 360 / 60 / 120 | idem |
| `short_shift_threshold_minutes` / `short_break_min_minutes` | int | 240 / 15 | idem |
| `sunday_off_max_weeks_commerce` / `sunday_off_weeks_other` | int | 3 / 4 | idem |
| `night_start_minute` / `night_end_minute` | int (minuto do dia) | 1320 / 300 (22:00 / 05:00) | idem |
| `night_hour_seconds` | int | 3150 (52min30s) | idem |
| `twelve_by_thirty_six_holiday_compensated` | boolean | true | true |
| `rule_sources` | jsonb | fonte por regra (ex.: `{"INTER_SHIFT_REST":"CLT art. 66"}`) | idem |

**`national_holidays` (global, só `SELECT` para a app):** `id uuid PK`, `date date UNIQUE`, `name varchar(80)`. Seed de 2026 a 2030: datas fixas da lei mais a Sexta-feira Santa (03/04/2026, 26/03/2027, 14/04/2028, 30/03/2029, 19/04/2030).

**`establishment_holidays`:** `id`, `company_id`, `establishment_id FK`, `date`, `name varchar(80)`, `scope` (`STATE`/`MUNICIPAL`), `created_by`, `created_at`. Índice único `(establishment_id, date)`.

**`scheduling` (V11):**

| Tabela | Campos principais | Restrições |
|---|---|---|
| `schedule_settings` | `company_id PK`, `week_start smallint` (1–7, ISO; padrão 1), `commerce boolean` (padrão false), `version` | linha criada sob demanda (ausente = padrão) |
| `shifts` | `id`, `company_id`, `code varchar(6)`, `name varchar(60)`, `start_minute`, `end_minute`, `sunday_start_minute?`, `sunday_end_minute?` (minuto do dia, 0–1439), `break_minutes int`, `break_slot_minutes int[]` (faixas de café, na ordem; ajuste da tarefa 4, no lugar da tabela `shift_break_slots`), `archived_at`, `version` | `start = end` é turno de 24 h (`V15`); único `(company_id, lower(code))` entre ativos |
| `schedule_patterns` | `id`, `company_id`, `name varchar(60)`, `twelve_by_thirty_six boolean`, `archived_at`, `version` | único `(company_id, lower(name))` |
| `schedule_pattern_positions` | `pattern_id`, `position int`, `shift_id?` (nulo = folga) | PK `(pattern_id, position)`; 1 ≤ N ≤ 56 |
| `pattern_assignments` | `id`, `company_id`, `employee_id`, `pattern_id`, `anchor_date`, `valid_from`, `valid_to?`, `created_by`, `created_at` | sem sobreposição de vigência por funcionário (exclusão por `daterange`) |
| `pattern_assignment_overrides` | `assignment_id`, `position`, `shift_id?` | PK `(assignment_id, position)` |
| `coverage_requirements` | `id`, `company_id`, `department_id`, `shift_id`, `weekday`, `saturday`, `sunday`, `holiday` (int ≥ 0), `version` | único `(department_id, shift_id)` |
| `monthly_schedules` | `id`, `company_id`, `department_id`, `month date` (dia 1), `status`, `version_number int`, `published_at?`, `published_by?`, `published_violations jsonb?`, `created_at`, `version` | único `(department_id, month)` onde `status <> 'SUPERSEDED'` |
| `day_assignments` | `id`, `company_id`, `schedule_id FK`, `employee_id`, `date`, `kind` (`UNSET`/`WORK`/`REST`/`HOLIDAY_OFF`/`VACATION`/`MEDICAL_LEAVE`/`OTHER_LEAVE`), `shift_id?`, `break_start timestamp?`, `break_minutes?` | único `(schedule_id, employee_id, date)`; índice `(company_id, employee_id, date)` |
| `work_segments` | `day_assignment_id`, `position`, `start_at timestamp`, `end_at timestamp` | `end_at > start_at`; nesta entrega, 1 por dia |
| `known_warnings` | `id`, `company_id`, `rule_code`, `reason varchar(500)`, `created_by`, `created_at`, `revoked_by?`, `revoked_at?` | `reason` ≥ 10 caracteres |
| `known_warning_employees` | `known_warning_id`, `employee_id` | PK composta |
| `holiday_balance_openings` | `id`, `company_id`, `employee_id`, `as_of date`, `owed_days int ≥ 0`, `holidays_worked_in_year int ≥ 0`, `note`, `created_by`, `created_at` | a mais recente vale |

- `employee_id` e `department_id` são `uuid` sem FK entre módulos. É o mesmo padrão de `manager_scopes` → `departments`: as FKs ficam dentro do módulo.
- A integridade é garantida pelos portos (`RosterPort`, `DepartmentPort`), que validam no serviço.

## 5. Contratos de API

Todas as rotas usam o tenant da sessão, Problem Details nos erros e `412`/`428` no `If-Match`. A suspensão é bloqueada pelo `SubscriptionWriteGuardFilter` (403 `subscription-suspended`). Fora do escopo ou fora do papel → 404.

### Configuração (`COMPANY_ADMIN` escreve; `MANAGER` lê)

| Método | Rota | Entrada | Saída | Erros |
|---|---|---|---|---|
| GET/PUT | `/api/v1/schedule-settings` | `{ weekStart, commerce }` | `200 { weekStart, commerce }` + `ETag` | `400`, `412` |
| GET | `/api/v1/shifts?status=ACTIVE\|ARCHIVED` | — | `200 [ShiftV1]` | — |
| POST | `/api/v1/shifts` | `{ code, name, start, end, sundayStart?, sundayEnd?, breakMinutes, breakSlots[] }` | `201 ShiftV1` | `400`, `409 shift-code-taken`, `422 invalid-shift-times` |
| PUT | `/api/v1/shifts/{id}` | idem (`If-Match`) | `200 ShiftV1` | `404`, `409`, `412`, `422` |
| POST | `/api/v1/shifts/{id}/archive` · `/reactivate` | — | `200 ShiftV1` | `404` |
| GET | `/api/v1/schedule-patterns?status=` | — | `200 [PatternV1]` | — |
| GET | `/api/v1/schedule-patterns/templates` | — | `200 [{ key, name, positions[] }]` (posições como `WORK`/`REST`, o admin escolhe os turnos) | — |
| POST/PUT | `/api/v1/schedule-patterns[/{id}]` | `{ name, twelveByThirtySix, positions: [shiftId \| null] }` | `201/200 PatternV1` | `400`, `409 pattern-name-taken`, `422 pattern-length-locked` (padrão em uso não muda de tamanho), `422 shift-archived` |
| POST | `/api/v1/schedule-patterns/{id}/archive` · `/reactivate` | — | `200` | `404` |
| GET | `/api/v1/holidays?establishmentId=&year=` | — | `200 [{ id?, date, name, scope }]` (nacionais + locais) | `404` |
| POST | `/api/v1/holidays` | `{ establishmentId, date, name, scope }` | `201` | `409 holiday-exists`, `422 national-holiday` |
| DELETE | `/api/v1/holidays/{id}` | — | `204` | `404` (nacional não tem id) |
| GET | `/api/v1/coverage-requirements?departmentId=` | — | `200 [{ shiftId, weekday, saturday, sunday, holiday }]` + `ETag` | `404` |
| PUT | `/api/v1/coverage-requirements?departmentId=` | lista completa (`If-Match`) | `200` | `400`, `404`, `412` |

### Atribuição de padrão (`COMPANY_ADMIN` e `MANAGER` no escopo)

| Método | Rota | Entrada | Saída | Erros |
|---|---|---|---|---|
| GET | `/api/v1/employees/{id}/pattern-assignments` | — | `200 [AssignmentV1]` (histórico) | `404` |
| POST | `/api/v1/employees/{id}/pattern-assignments` | `{ patternId, anchorDate, validFrom, overrides: [{ position, shiftId \| null }] }` | `201 AssignmentV1` (a anterior fecha na véspera) | `404`, `422 valid-from-in-past`, `422 position-out-of-range`, `422 pattern-archived` |
| POST | `/api/v1/employees/{id}/pattern-assignments/preview` | idem | `200 { days: [DayV1], violations: [ViolationV1] }` (4 semanas a partir de `validFrom`, só regras por funcionário) | `404`, `422` |
| GET | `/api/v1/employees/{id}/holiday-balance` | — | `200 { balance, workedInYear, entries[] }` | `404` |
| PUT | `/api/v1/employees/{id}/holiday-balance/opening` | `{ asOf, owedDays, holidaysWorkedInYear, note }` | `200` | `403→404` gestor, `400` |

### Escala do mês (`COMPANY_ADMIN` e `MANAGER` no escopo; `{month}` = `yyyy-MM`)

| Método | Rota | Entrada | Saída | Erros |
|---|---|---|---|---|
| GET | `/api/v1/schedules/{departmentId}/{month}` | — | `200 ScheduleGridV1` + `ETag` | `404` (setor fora do escopo **ou** sem rascunho: corpo `type schedule-not-generated` para distinguir na tela) |
| POST | `/api/v1/schedules/{departmentId}/{month}/generate` | — | `201 ScheduleGridV1` | `404`, `409 schedule-exists` |
| POST | `.../regenerate` | `{ employeeIds[] }` (`If-Match`) | `200 ScheduleGridV1` | `409 schedule-published`, `412` |
| PATCH | `.../days` | `{ changes: [{ employeeId, date, kind, shiftId?, breakStart? }] }` (`If-Match`) | `200 ScheduleGridV1` | `409 schedule-published`, `412`, `422 blocking-violation { violations }`, `422 day-locked` |
| GET | `.../holiday-queue?date=` | — | `200 { date, byShift: [{ shiftId, needed, suggested: [employeeId] }], order: [{ employeeId, workedInYear, workedLast }] }` | `404`, `422 not-a-holiday` |
| POST | `.../publish` | `{ acknowledged: [violationKey] }` (`If-Match`) | `200 ScheduleGridV1` | `409 warnings-not-acknowledged { violations }`, `409 schedule-published`, `412` |

`ScheduleGridV1`:
- **Cabeçalho:** `department`, `month`, `status`, `publishedAt?`, `publishedBy? { id, name }`, `settings { weekStart }`.
- **Calendário:** `days: [{ date, dayType (WEEKDAY/SATURDAY/SUNDAY/HOLIDAY), holidayName? }]`, `shifts: [ShiftRefV1]`.
- **Linhas:** `rows: [{ employeeId, name, jobTitle, patternName?, cells: [{ date, kind, shiftId?, start?, end?, breakStart?, locked?: reason }], totals: { weeks: [{ start, minutes }], monthMinutes, nightMinutes }, holidayBalance }]`.
- **Cobertura:** `coverage: [{ date, shiftId, required, scheduled, breakGaps: [{ time, working }] }]`.
- **Violações:** `violations: [ViolationV1 { key, code, severity, employeeId?, dates[], facts{}, legalSource, known }]`.

### Avisos conhecidos (`COMPANY_ADMIN`; `MANAGER` só com funcionários do escopo)

| Método | Rota | Entrada | Saída | Erros |
|---|---|---|---|---|
| GET | `/api/v1/known-warnings?departmentId=` | — | `200 [{ id, ruleCode, employees[], reason, createdBy, createdAt }]` (ativos) | — |
| POST | `/api/v1/known-warnings` | `{ ruleCode, employeeIds[], reason }` | `201` | `400` (motivo curto), `404` (funcionário fora do escopo), `422 not-a-legal-warning` |
| DELETE | `/api/v1/known-warnings/{id}` | — | `204` (revoga) | `404` |

`SecurityConfig`:
- `GET` de `shifts`, `schedule-patterns`, `schedule-settings`, `holidays` e `coverage-requirements`: admin e gestor; escrita só admin.
- `schedules/**` e `known-warnings/**`: admin e gestor.
- `employees/**`: já liberado para admin e gestor.
- `holiday-balance/opening`: só admin, checado no serviço.

## 6. Frontend

- **Telas/componentes novos:**
  - `views/ScheduleSetupView` (admin): abas Turnos, Padrões, Feriados, Cobertura e Geral. Componentes em `components/schedule-setup/`:
    - `ShiftList`, `ShiftDialog` (com faixas de café), `PatternList`;
    - `PatternEditor`: posições como uma fila de seletores, com botão "a partir de modelo";
    - `HolidayList` (por unidade e ano), `HolidayDialog`;
    - `CoverageTable`: setor → linhas por turno, colunas por tipo de dia;
    - `ScheduleSettingsForm`.
  - `views/ScheduleView` (admin e gestor): seletor de setor e mês, estado "Gerar rascunho". Componentes em `components/schedule/`:
    - `ScheduleGrid` (`role="grid"`), `GridRow`, `GridCell`;
    - `CellPicker`: menu com turnos, folga, folga de feriado, férias, atestado e outro afastamento;
    - `BreakPicker`, `CoverageRow`, `TotalsCells`;
    - `ViolationPanel`: agrupado por severidade, com o grupo de conhecidos recolhido e `aria-live="polite"`;
    - `ViolationMessage`: texto a partir de `code` + `facts`;
    - `HolidayQueueDialog`, `RegenerateDialog`;
    - `PublishDialog`: lista os avisos graves e tem o botão "Publicar mesmo assim";
    - `KnownWarningDialog`, `PublishedBadge`.
  - Detalhe do funcionário: `components/employee/PatternAssignmentCard`, `PatternAssignmentDialog` (com prévia), `HolidayBalanceCard`.
- **Componentes alterados:** `AppRoutes`/`lazyViews` (`/escala`, `/escala/configurar`), `utils/navItems` ("Escala" para admin e gestor, "Configurar escala" só admin), `EmployeeDetailContent`.
- **Estados:**
  - carregando: esqueleto da grade;
  - vazio: setor sem funcionários, ou mês sem rascunho com o botão "Gerar rascunho";
  - erro: `ProblemAlert`;
  - sucesso: toast curto;
  - escala publicada: grade somente leitura com selo.
- **Seleção e teclado:** ficam em `hooks/useGridSelection`, com lógica pura e testável:
  - setas movem o foco (roving tabindex);
  - Shift+setas estende a seleção;
  - "Selecionar vários" estende a seleção no próximo toque ou clique, sem o Shift;
  - Enter abre o `CellPicker`;
  - Esc limpa.
- **Hooks e services:**
  - `services/`: `scheduleService` (grade, gerar, regerar, `PATCH` com `If-Match`, publicar, fila), `shiftService`, `patternService`, `holidayService`, `coverageService`, `scheduleSettingsService`, `patternAssignmentService`, `knownWarningService`, `holidayBalanceService`;
  - `hooks/`: `useSchedule` (chave `["schedules", departmentId, month]`, `staleTime` compartilhado = 0), `useScheduleEdit` (mutação que troca o cache pela grade devolvida e guarda o `ETag`), `useShifts`, `usePatterns`, `useHolidays`, `useCoverage`, `useKnownWarnings`, `usePatternAssignment`;
  - `utils/violationMessages.ts`: `code` + `facts` → texto em português com a fonte e o aviso "não é parecer jurídico".
- **Tipos:** `types/schedule.ts` escrito à mão a partir do `types/api.ts` regenerado, como nas telas anteriores.

## 7. Decisões técnicas

| Decisão | Por quê | Alternativa descartada |
|---|---|---|
| `scheduling` hexagonal, com domínio Java puro | `folder-structure.md`: domínio rico, muda com a lei, testes tabelados sem Spring | Camadas como os outros módulos |
| Atribuição de padrão no `scheduling` (decidido em 22/12/2026) | Padrão e gerador moram lá; evita `workforce ↔ scheduling` | No `workforce`, como dizia a `folder-structure.md` (atualizada nesta entrega) |
| `EmployeeRoster` (API pública do `workforce`) dá os dias no setor | O `workforce` já sabe vínculo e postagens; o `scheduling` não duplica essa regra | O `scheduling` ler as tabelas do `workforce` |
| Parâmetros legais na `labor_policies` com vigência | `domain.md` §3: nada de constante; a lei muda por data (1 → 2 repousos em 16/12/2026) | Constantes no código ou parâmetros só em `LaborAgreement` (que fica para depois) |
| Média do mês com fórmula provisória numa regra isolada (decidido em 22/12/2026) | Texto oficial não conferido; trocar depois mexe em uma classe | Deixar a média para depois |
| Domingo na 12x36 sempre ADVISORY (decidido em 22/12/2026) | Controvérsia jurídica (CNI, STF) | Aplicar igual ou ignorar |
| 12x36 marcada no padrão (`twelveByThirtySix`) | O sistema precisa saber quem está em 12x36 (feriado compensado, domingo) sem adivinhar pelo ciclo | Detectar pelo formato do ciclo |
| Backend recalcula a grade inteira a cada `PATCH` e a devolve | Regra trabalhista só no backend; 50 × 31 dias é barato; um contrato só | Validar no frontend ou devolver só deltas |
| Backend devolve `code` + `facts`; o frontend monta o texto | Texto em português num lugar, testável, sem regra no cliente; o snapshot guarda fatos, não frases | Texto pronto do backend (mistura idioma e i18n no domínio) |
| `ETag` por escala (não por célula) | Simples; a edição é rápida e o conflito é raro; a tela recarrega com aviso | Bloqueio pessimista ou merge por célula |
| Dia fora do vínculo ou do setor sem `DayAssignment` (travado) | A fonte da verdade continua sendo o `workforce`; a transferência no meio do mês fica coerente | Gravar dias "OUTSIDE" |
| `WorkSegment` em tabela própria, já como lista | Visão §5: o turno partido entra sem migração de dados | Colunas `start/end` no dia |
| Saldo de feriados derivado (abertura + escalas) | `domain.md` §7 favorece derivar; nada para manter em sincronia | Livro-razão persistido |
| Feriados nacionais numa tabela global com seed 2026–2030 | São dados da lei, mudam por lei (Consciência Negra em 2024); seguem o padrão da `labor_policies` | Calcular no código |
| Chave da violação = hash de `code + employeeId + datas` | Confirmação da publicação estável entre recálculos | Id aleatório por recálculo |

## 8. Segurança e privacidade

- **Tenant:** sempre da sessão; RLS em todas as tabelas novas de tenant. `national_holidays` e `labor_policies` são globais e só de leitura.
- **Gestor:**
  - escala e cobertura só dos setores dele (`AccessScope.canAccessDepartment`);
  - atribuição e saldo só de funcionário que o `workforce` diz ser legível/escrevível por ele;
  - avisos conhecidos só com funcionários do escopo;
  - fora disso, 404.
- **Admin:** configuração (turnos, padrões, feriados, cobertura, geral) e saldo inicial são só dele; o gestor recebe 404 nas escritas (regra de 22/12/2026).
- **Entrada:**
  - `@Valid` nos DTOs; `month` no formato `yyyy-MM` e dentro de ±24 meses;
  - lote do `PATCH` com no máximo 2.000 mudanças;
  - posições do padrão com no máximo 56;
  - motivo do aviso conhecido entre 10 e 500 caracteres.
- **Auditoria** (`AuditLog`, sem dados pessoais além de ids): `shift.*`, `pattern.*`, `holiday.*`, `coverage.updated`, `pattern-assignment.created`, `schedule.generated`, `schedule.regenerated`, `schedule.published`, `known-warning.created/revoked`, `holiday-balance.opening-set`.
- **LGPD:** ausências marcadas na grade guardam só o tipo (férias, atestado, outro), nunca CID nem documento.

## 9. Estratégia de testes

| Nível | O que cobrir | Ferramenta |
|---|---|---|
| Unitário (domínio) | Cada `ScheduleRule`, tabelado, nos limites (= limite não avisa; limite + 1 avisa), nas transições de lei (15→16/12/2026 e 15→16/12/2027), em meses de 28, 30 e 31 dias e na virada do mês; `CycleGenerator` (âncora antes e depois do mês, ajustes, ciclo de 14 dias do posto); `BreakPlanner`; `HolidayQueue`; `HolidayBalance`; `PlannedHours` (turno que atravessa a meia-noite, hora noturna reduzida); `RuleEngine` (marca conhecidas) | JUnit 5 + AssertJ, sem Spring |
| Integração | Cada endpoint (feliz, erros, `ETag`); gerar → editar → publicar; `422 blocking-violation` faz rollback; `409 warnings-not-acknowledged`; publicada somente leitura; `EmployeeRoster` (admissão, desligamento e transferência no mês); feriados por unidade; `V10` (parâmetros nas 3 vigências) | Spring Boot Test + Testcontainers |
| Isolamento (obrigatório) | Gestor do setor A contra o setor B em cada rota de escala, cobertura, atribuição, saldo e avisos conhecidos → 404; gestor nas escritas de configuração → 404; `TenantIsolation` empresa A × B nas rotas novas; `RlsIT` estendido às tabelas novas | Testcontainers |
| Desempenho | `PATCH` numa escala de 50 funcionários × 31 dias em menos de 1 s (IT com tempo medido, folga para a CI) | Testcontainers |
| Frontend | `useGridSelection` (teclado); `ScheduleGrid` (aplicar valor em seleção, célula travada, somente leitura); `ViolationPanel` e `violationMessages` (texto por código); `PublishDialog`; `PatternEditor`; `CoverageTable`; `PatternAssignmentDialog` com prévia; estados de carregando, vazio e erro | Vitest + Testing Library + MSW |
| E2E | Admin configura turnos M/T e o padrão de 14 dias, atribui a 4 frentistas com folgas fixas, gera fevereiro/2027, vê o aviso de interjornada sáb→dom, marca como conhecido, aplica a fila de um feriado e publica confirmando os avisos; gestor de outro setor não vê a escala | Playwright |

## 10. Dependências

Nenhuma. A grade é feita com os componentes atuais (Tailwind/shadcn). Datas no backend com `java.time`; no frontend, com as funções de `utils/formatDate`.

## 11. Riscos técnicos

| Risco | Impacto | Mitigação |
|---|---|---|
| Interpretação legal errada (média do mês, art. 4º §3º, domingo na 12x36) | Alto | Uma regra por classe, parâmetros com vigência e `rule_sources`, texto "não é parecer jurídico", testes tabelados; trocar uma regra não mexe nas outras |
| Grade grande lenta no navegador (50 linhas × 31 colunas + totais) | Médio | Células puras e memoizadas pelo React Compiler; sem bibliotecas novas; medir no teste de componente |
| Recalcular tudo a cada `PATCH` ficar lento | Médio | Teste de desempenho com 50 × 31; consultas em lote (roster, feriados, regras por data únicas) |
| Semana que cruza mudança de lei (limite proporcional) | Médio | Casos tabelados na semana de 12 a 18/12/2026 |
| Transferência no meio do mês e dias do mês anterior em outro setor | Médio | `EmployeeRoster` testado; contexto busca os 6 dias por funcionário em qualquer escala |
| Escopo do gestor esquecido numa rota nova | Alto | Teste de isolamento por rota (critério de pronto) |
| Grade inacessível por teclado | Médio | Padrão WAI-ARIA de grid, `useGridSelection` testado, revisão com `web-design-guidelines` |

## 12. Rastreabilidade

| Requisito do PRD | Onde é atendido |
|---|---|
| RF-01 | `schedule_settings`, `GET/PUT /schedule-settings`, `ScheduleSettingsForm`; `WeeklyRestRule`/`WeeklyHoursRule` usam `weekStart` |
| RF-02 | `shifts` (`break_slot_minutes`), `/shifts`, `ShiftDialog` |
| RF-03 | `ShiftTimes` (fim ≤ início = dia seguinte), `WorkSegment` com `LocalDateTime`, `PlannedHoursTest` |
| RF-04 | `schedule_patterns` + posições, `/schedule-patterns`, `PatternEditor` |
| RF-05 | `GET /schedule-patterns/templates` (sem 6x1), botão "a partir de modelo" |
| RF-06 | `pattern_assignments` + overrides, `POST /employees/{id}/pattern-assignments`, `PatternAssignmentDialog` |
| RF-07 | `POST .../preview`, prévia no diálogo |
| RF-08 | `national_holidays` (seed), `establishment_holidays`, `HolidayCalendar`, `/holidays`, `HolidayList` |
| RF-09 | `coverage_requirements`, `/coverage-requirements`, `CoverageTable` |
| RF-10 | `GenerateScheduleUseCase`, `CycleGenerator`, `RosterPort`/`EmployeeRoster`, `POST .../generate` |
| RF-11 | `POST .../regenerate`, `RegenerateDialog` |
| RF-12 | `PATCH .../days`, `ScheduleGrid` + `useGridSelection` + `CellPicker` |
| RF-13 | `PlannedHours`, `totals` e `coverage` no `ScheduleGridV1`, `TotalsCells`, `CoverageRow` |
| RF-14 | Gerador só roda em `generate`/`regenerate`; IT "mudar padrão não altera rascunho" |
| RF-15 | `RuleEngine`, `ViolationV1`, `ViolationPanel`, marcação na célula |
| RF-16 | `OverlapRule`, `OutsideEmploymentRule`, `WorkOnAbsenceRule`, `ShiftTimes`; `422 blocking-violation` com rollback |
| RF-17 | Severidades LEGAL_WARNING/ADVISORY não bloqueiam `PATCH` nem `publish` (só pedem confirmação) |
| RF-18 | `LaborRulesPort.forDate` por data; testes nas transições |
| RF-19 | `ScheduleContext` com os 6 dias anteriores em qualquer escala; teste da virada do mês |
| RF-20 | `violationMessages` sempre anexa o aviso; teste |
| RF-21 | `InterShiftRestRule` |
| RF-22 | `ConsecutiveWorkDaysRule` |
| RF-23 | `WeeklyRestRule` |
| RF-24 | `WeeklyHoursRule`, `MonthlyAverageRule` (excedente em `facts`) |
| RF-24A | `DailyHoursRule` |
| RF-25 | `IntraShiftBreakRule` |
| RF-26 | `SundayOffRule` + `schedule_settings.commerce` + `twelveByThirtySix` |
| RF-27 | `HolidayCompensationRule`, `HolidayBalance` |
| RF-28 | `CoverageRule` |
| RF-29 | `BreakPlanner`, `breakStart` no `PATCH`, `BreakPicker` |
| RF-30 | `BreakCoverageRule`, `breakGaps` |
| RF-31 | `GET /employees/{id}/holiday-balance`, `HolidayBalanceCard`, saldo na linha da grade |
| RF-32 | `holiday_balance_openings`, `PUT .../holiday-balance/opening` |
| RF-33 | `HolidayQueue`, `GET .../holiday-queue`, `HolidayQueueDialog` |
| RF-34 | `known_warnings`, `/known-warnings`, `RuleEngine` marca `known`, `KnownWarningDialog` |
| RF-35 | `PublishScheduleUseCase`, `POST .../publish`, snapshot, `PublishDialog`, `409 schedule-published` |
| RF-36 | `AccessScope.canAccessDepartment` nos casos de uso; testes de isolamento |
| RF-37 | `SecurityConfig` (escrita de configuração só admin); menu por papel |
| RF-38 | `SubscriptionWriteGuardFilter` cobre as rotas novas; IT |

## 13. Fora do escopo técnico

- `LaborAgreement` e `EffectiveRulesResolver` com convenção: nesta entrega, `LaborRulesPort` lê só a `LaborPolicy`. O ponto de troca já fica isolado no adaptador.
- Versões N+1, `ScheduleRevision`, diff e notificações (`ScheduleRevised`, `SchedulePublished` consumidos pelo `notification`): próximo PRD. O evento `SchedulePublished` pode ser publicado já, sem ouvinte.
- Turno partido (mais de 1 `WorkSegment`), arrastar e soltar, solver, cópia de mês.
- Cache de violações e recálculo incremental: só se o teste de desempenho falhar.
- Exportação PDF/Excel e a visão do funcionário.
