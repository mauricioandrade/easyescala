# Folder Structure

Follow this structure whenever you create, move or rename files. Also follow the other rule files that `AGENTS.md` lists for the task.
All folder, file and package names are in English. Lines starting with *PT:* are short Portuguese notes for the human reader.

## General rules
- Put every new file in the folder this document defines for it.
- If no folder fits, ask before creating a new top-level folder or package.
- Never move or rename existing folders without asking.

*PT: todo arquivo novo vai na pasta definida aqui. Não achou lugar? Pergunte antes de criar pasta nova. Nunca mova nem renomeie pastas sem pedir.*

## Repository root
```text
easyescala/
├── AGENTS.md              overview, commands, restrictions
├── CLAUDE.md              @AGENTS.md
├── EasyEscala-visao.md    product vision (source of truth for business decisions)
├── .agents/rules/         detailed rules (this file included)
├── .agents/skills/        project skills (.claude/skills/ links here)
├── tasks/                 SDD artifacts: tasks/prd-[slug]/{prd,techspec,tasks,qa,revisao}.md
├── backend/               Java API (Maven, Spring Boot 4, Java 25)
├── frontend/              React PWA (Vite + TypeScript)
├── e2e/                   end-to-end tests (Playwright)
└── docker-compose.yml     local infrastructure (PostgreSQL, MinIO, Mailpit)
```

## Backend

### Architecture
This project uses: **Modular monolith (Spring Modulith), package by module**.
- `scheduling` uses **Hexagonal (Ports and Adapters)**: it holds the real business rules (rule engine, generator, publication).
- Every other module (`identity`, `company`, `workforce`, `absence`, `billing`, `notification`, `platform`) uses **Layered, package by feature** (`web` → `service` → `data`).
- Do not use Hexagonal outside `scheduling`, and do not use Layered inside it, unless I approve.

*PT: monolito modular. Só o `scheduling` é hexagonal (domínio rico, muda com a lei, testes pesados); o resto é CRUD em camadas, sem cerimônia.*

### Standard layout (Maven)
```text
backend/
├── pom.xml
├── mvnw, .mvn/
└── src/
    ├── main/
    │   ├── java/br/com/easyescala/   base package
    │   └── resources/                config and migrations
    └── test/
        ├── java/br/com/easyescala/   same packages as main
        └── resources/                test config and data
```

### Modules
```text
br/com/easyescala/
├── EasyEscalaApplication.java
├── identity/       users, login, roles, memberships, invitations, password reset   (layered)
├── company/        companies, establishments, departments, holidays, labor agreements (layered)
├── workforce/      employees, employee import, roster for schedules             (layered)
├── scheduling/     shifts, patterns, pattern assignments, generator, rules     (HEXAGONAL)
├── absence/        absences, medical certificates, vacations                   (layered)
├── billing/        subscription, plan, active-employee limit, trial            (layered)
├── notification/   in-app notifications and e-mail sending (EmailSender port)  (layered)
├── platform/       PLATFORM_ADMIN use cases: orchestrates company + billing + identity (layered)
└── shared/         tenant/AccessScope, audit, errors (Problem Details), time utilities, config
```

Module rules (checked by a Spring Modulith `ApplicationModules.verify()` test):
- A module uses another only through its **public API**: classes in the module's root package (services, events, DTOs). Never import another module's `data`, `domain` or `adapter` packages.
- Prefer domain events (`SchedulePublished`, `AbsenceApproved`, `ScheduleRevised`) over direct calls when the caller does not need an answer.
- `shared` never imports from another module.

*PT: módulo fala com outro só pela API pública (pacote raiz) ou por evento. O teste do Spring Modulith quebra se alguém atravessar a fronteira.*

### Layered module (company, workforce, identity, absence, billing, notification, platform)
```text
company/
├── CompanyService.java          public API of the module (root package)
├── web/                         controllers and request/response DTOs, versioned (see api.md)
│   └── v1/  EstablishmentControllerV1, CreateEstablishmentRequestV1, EstablishmentResponseV1
├── service/                     business rules and transactions
└── data/                        JPA entities and repositories
```
Dependency rules:
- `web` → `service` → `data`. Never the other way around.
- Controllers never call repositories directly.
- Entities never cross the HTTP boundary: controllers receive and return DTOs (`record`).

```java
// Bad: controller talks to the database and exposes the entity
@GetMapping("/{id}")
Employee find(@PathVariable UUID id) { return employeeRepository.findById(id).orElseThrow(); }

// Good
@GetMapping("/{id}")
EmployeeResponseV1 find(@PathVariable UUID id) { return mapper.toResponse(employeeService.findById(id)); }
```

### Hexagonal module (scheduling)
```text
scheduling/
├── domain/                   pure Java: MonthlySchedule, DayAssignment, WorkSegment, SchedulePattern,
│   │                         Violation, LaborPolicy, LaborAgreement values
│   ├── rule/                 one class per ScheduleRule (WeeklyLimitRule, TwoRestDaysRule, InterShiftRestRule...)
│   └── generator/            cycle generator + Strategy for special patterns
├── application/
│   ├── port/in/              use cases (GenerateScheduleUseCase, PublishScheduleUseCase, ReviseScheduleUseCase)
│   ├── port/out/             what the domain needs (ScheduleRepositoryPort, HolidayPort, NotificationPort)
│   └── service/              use case implementations (Spring beans, transactions)
└── adapter/
    ├── in/web/v1/            controllers + DTOs + mappers, call port/in
    └── out/persistence/      JPA entities and repositories, implement port/out
```
Rule: `domain` and `application/port` never import Spring, JPA, Jackson or anything from `adapter`. The domain receives time through a `Clock` and never reads constants for legal limits: it asks `EffectiveRulesResolver` / `LaborPolicyProvider.forDate(date)`.

*PT: o núcleo do `scheduling` é Java puro e testável sem Spring. Limites da lei vêm sempre do resolvedor com vigência, nunca de constante.*

### Resources
```text
src/main/resources/
├── application.yml
└── db/migration/             Flyway: V1__create_companies.sql (one migration per change, never edit an applied one)
```

### Tests
Test packages mirror main. Name = class under test + `Test` (unit) or `IT` (integration).
```text
src/test/java/br/com/easyescala/
├── ModularityTest.java                                  Spring Modulith verify()
├── scheduling/domain/rule/WeeklyLimitRuleTest.java      pure unit, table-driven
└── workforce/web/v1/EmployeeControllerV1IT.java         full HTTP + Testcontainers
```

## Frontend
```text
frontend/
├── index.html
├── package.json
├── public/                   static files served as-is (favicon, robots.txt)
└── src/
    ├── main.tsx              entry point
    ├── App.tsx               root component: providers and routes
    ├── assets/               images, fonts and icons imported by code
    ├── components/           UI pieces: small, reusable, no data fetching
    │   ├── ui/               generic base components (Button, Input, Modal)
    │   └── order/            components of one feature (OrderCard, OrderList)
    ├── views/                screens: one per route, compose components and hooks
    ├── hooks/                custom hooks: state, effects and data logic
    ├── services/             backend access: HTTP calls only
    ├── types/                shared TypeScript types
    ├── utils/                pure helper functions, no React
    └── test/                 test setup and shared mocks (MSW handlers in test/mocks/)
```

*PT: `components` desenha, `views` são as telas (uma por rota), `hooks` guardam a lógica, `services` falam com o backend, `types` têm os tipos, `utils` são funções puras e `assets` as imagens e fontes.*

Dependency rules:
- `views` → `components` and `hooks`; `components` → `hooks`; `hooks` → `services`.
- `components` never import from `views` or `services`.
- `types` and `utils` never import from the other folders.

*PT: a tela usa componentes e hooks; o hook usa o service. Componente nunca chama service direto nem importa uma tela.*

Naming:
| Folder | File name | Example |
|---|---|---|
| `components/` | PascalCase | `OrderCard.tsx` |
| `views/` | PascalCase + `View` | `OrderListView.tsx` |
| `hooks/` | `use` + PascalCase | `useOrders.ts` |
| `services/` | camelCase + `Service` | `orderService.ts` |
| `types/` | camelCase, one domain per file | `order.ts` (exports `Order`) |
| `utils/` | camelCase, named after the function | `formatCurrency.ts` |

### Tests
- Unit and component tests sit next to the file: `OrderCard.tsx` + `OrderCard.test.tsx`.
- `src/test/` holds only the setup (`setup.ts`) and shared mocks.
- End-to-end tests live in `e2e/` at the repository root.

*PT: o teste fica ao lado do arquivo testado. A pasta `test/` só tem a configuração e os mocks compartilhados. Teste E2E fica fora do frontend, na raiz.*
