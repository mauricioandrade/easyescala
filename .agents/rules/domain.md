# EasyEscala Domain Rules

Follow these rules whenever you touch business logic, the database model or an endpoint. The full reasoning is in `EasyEscala-visao.md` (section numbers in brackets). If code and the vision document disagree, ask me.
All code, names and identifiers are in English. Lines starting with *PT:* are short Portuguese notes for the human reader; never write Portuguese comments in code.

## 1. Scope
- EasyEscala is **schedule management only**: plan, validate against the law, publish, handle absences. [§2]
- **Out of scope:** time clock (ponto), timesheet, hour bank, AFD/AEJ, salaries and any money value (R$). Hours are always **planned hours**. [§2, §10.1]
- No sector-specific logic (gas station, hospital...). Sector rules come from configuration. [§1]
*PT: só escala. Nada de ponto, banco de horas ou valores em reais. Nada específico de um setor no código.*

## 2. Multi-tenancy and roles [§3, §8.4]
- Shared schema: every tenant table has `company_id`, plus PostgreSQL Row-Level Security as a second barrier.
- Roles live in `Membership(user, company, role)`, never on `User`. Roles: `PLATFORM_ADMIN`, `COMPANY_ADMIN`, `MANAGER`, `EMPLOYEE`.
- `MANAGER` access comes from `ManagerScope(membership, department)` (N:N). An employee belongs to one department at a time, with transfer history.
- Access is resolved by `AccessScope` (see `api.md` section 7). Denied → 404.
*PT: isolamento por `company_id` + RLS; papel fica no `Membership`; gestor só vê os setores dele.*

## 3. Labor rules are data with validity, never constants [§5]
- Every legal parameter (weekly limit 44 → 42 h on 2026-12-16 → 40 h on 2027-12-16, rest days, breaks) comes from `LaborPolicyProvider.forDate(date)`.
- Effective value = current `LaborAgreement` (company collective agreement, closed list of parameters, with `validFrom`/`validTo`) if present, else `LaborPolicy`. Resolved only in `EffectiveRulesResolver`.
- A `LaborAgreement` can never be built with a value beyond the legal limit (422). A started validity period is never edited: a new one is created.
- One month can cross a law change: always resolve per **date**, not per month.
*PT: limite da lei sempre com vigência e resolvido por data. Convenção coletiva só restringe dentro do limite legal.*

## 4. Rule engine and severity [§5]
- `validate(MonthlySchedule, context) → List<Violation>`; context = month + last 6 days of the previous month + holidays + effective rules per date.
- Each `ScheduleRule` is an independent class returning `Violation(code, severity, employee, dates, message)`.
- Severities:
  - `BLOCKING`: only the physically impossible or contradicting data (overlapping shifts, work during approved absence/vacation, employee not hired or already dismissed, end before start). Cannot be saved.
  - `LEGAL_WARNING`: law rules (11 h inter-shift rest, more than 6 consecutive days, fewer than 2 rest days in the week, weekly/monthly limit, break rules, worked holiday without compensation). **Never blocks**; publishing requires explicit confirmation, recorded in the version.
  - `ADVISORY`: good practices and "preferably" rules. Display only.
- Recurring warnings can be marked as **known** (with a reason) per rule + employees (any occurrence of that rule for them): shown collapsed, no confirmation each month.
- Violations are **never persisted**; they are recalculated on every change. Only a snapshot is stored when publishing.
- Messages are in plain Portuguese: what the law asks, what the schedule has, the risk, and the source (e.g. "CLT art. 66"). Never present it as legal advice.
*PT: regra trabalhista avisa, nunca impede. Só o impossível bloqueia. Violação é calculada, não salva.*

## 5. Schedule model [§5]
- `SchedulePattern` = cycle of N positions, each a **shift code or rest** (not just work/rest) + `anchorDate`. Day D → `pattern[(D - anchor) mod N]`.
- `Shift` may have variants per day type (weekday vs Sunday/holiday) and 1+ `WorkSegment`s; it may define `breakSlots`.
- `CompanySettings.scheduleWeekStart` (default Monday) drives weekly totals and the 2-rest-days rule. `allowSplitShift` (default false) limits `DayAssignment` to one segment.
- After generation, `DayAssignment` is the source of truth; the pattern only generates and suggests.
- A shift crossing midnight belongs to the day it starts. Always compute with `LocalDateTime`/`ZonedDateTime` in `America/Sao_Paulo`, never `LocalTime` alone. Night hours: 22:00–05:00, reduced hour 52m30s.
- `MonthlySchedule` per department + month: `DRAFT → PUBLISHED → SUPERSEDED`. Draft edits are free. Changing a published schedule creates version N+1 with a mandatory `ScheduleRevision` (author, timestamp, reason with minimum length + optional category, diff) and notifies **only** affected employees.
- Holiday balance: each worked holiday creates one compensatory day off owed (1:1, configurable by agreement); a holiday on a rest day creates nothing.
- Minimum coverage per shift and day type is in the MVP.
*PT: padrão = ciclo de códigos de turno + âncora. Depois de gerado, o `DayAssignment` manda. Publicada é imutável; alterar exige motivo e gera nova versão.*

## 6. Sensitive data (LGPD) [§6.2, §8.6]
- Medical certificates are sensitive health data: encrypted storage (MinIO), short-lived pre-signed URLs, access only to company admin, the employee's manager and the employee, access log, retention policy. Never ask for or show the CID.
- Never log full CPF, tokens, passwords or certificate data.
- Invitation and password-reset tokens: 32 random bytes (`SecureRandom`), only the SHA-256 hash is stored, single use (invite 72 h, reset 1 h).
*PT: atestado é dado sensível: criptografado, URL temporária, acesso restrito e logado, sem CID. Token só com hash no banco.*

## 7. Billing [§6.7]
- `Subscription` per company: `TRIAL` (30 days) / `ACTIVE` / `PAST_DUE` / `SUSPENDED` / `CANCELLED`, `maxActiveEmployees`.
- Over the limit: block new employees and imports only. **Never** block existing schedules or viewing. `SUSPENDED` = read-only.
- Employee count is always derived (active employees), never a stored field.
*PT: cobrança nunca tira a escala do cliente. Contagem de funcionários é sempre calculada.*
