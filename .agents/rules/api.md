# API Rules

Follow these rules whenever you create or change an HTTP endpoint. Also follow `code-standards.md`, `java.md`, `folder-structure.md` and `tests.md`.
All code, names and identifiers are in English. Lines starting with *PT:* are short Portuguese notes for the human reader; never write Portuguese comments in code.

## 1. Every endpoint is versioned in the path

- Every public endpoint lives under `/api/v{major}/...`: `/api/v1/orders`, `/api/v1/orders/{id}`.
- Only the **major** version goes in the URL. No `v1.1`, no dates.
- Never create an endpoint without a version, not even for "internal" or "temporary" APIs.
- Actuator, health checks and OpenAPI docs are not versioned (`/actuator/health`, `/v3/api-docs`).

*PT: toda rota pública começa com `/api/v1/`. Só a versão major vai na URL. Health check e docs ficam fora.*

## 2. How to declare the version

Spring Boot 4 (Spring Framework 7): use the native API versioning. Declare the strategy once, then set `version` on the mapping.
```java
@Configuration
class ApiVersionConfig implements WebMvcConfigurer {
    @Override
    public void configureApiVersioning(ApiVersionConfigurer configurer) {
        configurer.usePathSegment(1);
    }
}

@RestController
@RequestMapping("/api/{version}/orders")
class OrderController {
    @GetMapping(path = "/{id}", version = "1")
    OrderResponseV1 findById(@PathVariable UUID id) { ... }
}
```

*PT: no Spring Boot 4 o versionamento é nativo: declare a estratégia uma vez e use `version = "1"` no mapping.*

## 3. What is a breaking change

A breaking change needs a **new major version**. Anything else ships in the current one.

| Breaking (new major) | Not breaking (same major) |
|---|---|
| Removing or renaming a field, endpoint or query param | Adding a new endpoint |
| Changing a field type or format (`"10.50"` → `10.5`) | Adding an optional field to a request |
| Making an optional request field required | Adding a field to a response |
| Changing status codes or error format | Adding a new enum value **only** if clients were told to ignore unknown values |
| Changing default sorting, paging or behavior | Performance and bug fixes that keep the contract |

- When in doubt, treat it as breaking and ask me.
- Never change the behavior of a published version silently.

*PT: quebrou o contrato (removeu, renomeou, mudou tipo, tornou obrigatório, mudou status code) → nova versão major. Só adicionou algo opcional → mesma versão. Na dúvida, pergunte.*

## 4. Versioning lives only at the edge

- The version exists only in the HTTP layer: controllers/resources and their request/response DTOs.
- `domain`, `application` and `service` code is never versioned. No `OrderServiceV2`, no `if (version == 2)` in business rules.
- When a new major is needed, create new DTOs (`OrderResponseV2`) and a mapper in the web adapter; both versions call the same use case.

```text
scheduling/adapter/in/web/          (hexagonal module)
├── v1/  ScheduleControllerV1, ScheduleResponseV1, ScheduleMapperV1
└── v2/  ScheduleControllerV2, ScheduleResponseV2, ScheduleMapperV2

workforce/web/                      (layered module)
└── v1/  EmployeeControllerV1, EmployeeResponseV1, EmployeeMapperV1
```

*PT: a versão é detalhe de transporte. O domínio e os casos de uso são um só; cada versão tem só o seu controller, seus DTOs e seu mapper, todos chamando o mesmo caso de uso.*

## 5. Deprecation

- When v2 is published, v1 keeps working and is marked deprecated with the `Deprecation` and `Sunset` response headers (Spring: `StandardApiVersionDeprecationHandler`).
- Remove an old version only after the sunset date and only when I ask.

*PT: v1 continua funcionando depois que a v2 sai, avisando pelos headers `Deprecation` e `Sunset`. Só remova quando eu pedir.*

## 6. Tests

- Every versioned endpoint has an integration test (`*IT`) that calls the full path (`/api/v1/...`) and asserts the response contract (fields and status code).
- When a v2 is created, the v1 tests stay and must keep passing.

*PT: teste de integração chamando a URL completa com a versão. Quando nasce a v2, os testes da v1 continuam lá, provando que nada quebrou.*

## 7. EasyEscala conventions (MANDATORY)

### Tenant and access scope
- The tenant (`companyId`) always comes from the authenticated session, **never** from the path, query or body. No `/companies/{companyId}/...` routes for tenant users (only `PLATFORM_ADMIN` routes under `/api/v1/platform/...` take a company id).
- Every request resolves an `AccessScope` (`COMPANY_ADMIN` → all departments, `MANAGER` → departments in `ManagerScope`, `EMPLOYEE` → self). Repositories of `Employee`, `MonthlySchedule`, `Absence` and similar receive the scope and filter by `company_id` and `department_id IN (...)`.
- Never trust a `departmentId` or `employeeId` from the request without checking it against the scope.
- A resource outside the scope returns **404 Not Found**, never 403, so its existence is not revealed.
*PT: empresa vem do token, nunca da URL. Todo acesso passa pelo `AccessScope`; fora do escopo é 404.*

### Errors: RFC 9457 Problem Details
- All errors use `application/problem+json` (`ProblemDetail`), produced by one global handler in `shared`.
- Bean Validation errors → 400 with the invalid fields. Business rule failures (missing revision reason, agreement value below the legal limit, plan limit reached) → **422** with a clear message in Portuguese for the end user.
- `BLOCKING` schedule violations → 422 with the list of violations. `LEGAL_WARNING` violations never block: publishing with them requires an explicit `acceptedWarnings` confirmation in the request.
*PT: erro sempre em Problem Details. Regra de negócio quebrada é 422; aviso trabalhista nunca bloqueia, só exige confirmação.*

### Concurrency
- Editable aggregates (`MonthlySchedule`, `LaborAgreement`, `Employee`) have `@Version`. GET returns an `ETag`; PATCH/PUT/publish require `If-Match` and return **412** when it is stale and **428** when it is missing.
*PT: lock otimista com `@Version` + `ETag`/`If-Match`, porque dois admins podem editar a mesma escala.*

### Shapes
- Collections are paginated: `?page=0&size=20&sort=name,asc`, response with `content` + page metadata. Max `size` 100.
- IDs are UUIDs. Dates in ISO-8601 (`2026-12-16`, `2026-12-16T05:00:00-03:00`); the domain zone is `America/Sao_Paulo`. Months as `YearMonth` (`2026-12`).
- Public endpoints (no login: invitations, password reset) live under `/api/v1/public/...` and are rate limited. Password reset always answers the same message, whether the e-mail exists or not.
- OpenAPI is generated by springdoc; the frontend generates its types from it (`openapi-typescript`). Never hand-write API types in the frontend.
- Never log or return a full CPF or medical certificate data in errors.
*PT: paginação padrão, UUID, datas ISO com fuso de São Paulo, rotas públicas com rate limit, OpenAPI gerado e tipos do frontend gerados a partir dele.*
