# Testing Rules

Follow these rules whenever you write or change code. Tests are part of the task, not an extra.
This file is the base for the whole project; examples are for the Java backend. For frontend (React) and E2E tests, also follow `tests-frontend.md`.
All code, names and identifiers are in English. Lines starting with *PT:* are short Portuguese notes for the human reader; never write Portuguese comments in code.

## 1. Coverage (CRITICAL)

- **Every new or changed behavior must have automated tests. This rule is critical and must never be skipped.**
- Minimum line coverage: **80%** (backend: JaCoCo, frontend: Vitest coverage). A task is not done if coverage drops below it.
- Coverage without assertions does not count. A test that only runs code without checking results is not a test.
- Prioritize what is critical for the business. In EasyEscala the critical areas are, in this order: (1) tenant and scope isolation, (2) the labor rule engine, (3) schedule publication/revision and authentication. They need more and deeper tests than a CRUD (see section 6).
*PT: todo comportamento novo ou alterado precisa de teste (regra crítica). Cobertura mínima de 80%, mas teste sem assertion não conta. Teste mais a fundo o que é crítico: checkout vale mais que cadastro de categoria.*

## 2. FIRST Principles

### Fast
Unit tests must run in milliseconds. Replace slow dependencies (database, HTTP, file system) with stubs.
*PT: teste de unidade roda em milissegundos. Troque banco, HTTP e arquivo por um stub (um substituto que devolve uma resposta pronta).*
```java
class ApprovingPaymentGateway implements PaymentGateway {
    public PaymentResult charge(Payment payment) {
        return PaymentResult.approved();
    }
}
```

### Independent
Tests never depend on each other or on execution order. Each test creates its own data.
*PT: um teste não depende de outro nem da ordem. Cada teste cria os próprios dados; assim, se um quebra, não derruba os outros.*
```java
// Bad: relies on a user created by another test
@Test
void shouldUpdateUserEmail() {
    userService.updateEmail(1L, "new@mail.com");
}

// Good
@Test
void shouldUpdateUserEmail() {
    var user = userRepository.save(UserFixture.active());

    userService.updateEmail(user.id(), "new@mail.com");

    assertThat(userRepository.findById(user.id()).orElseThrow().email()).isEqualTo("new@mail.com");
}
```

### Repeatable
Same result on every run, on any machine. Never depend on the current date/time, random values or real external APIs.
- Dates: inject a `java.time.Clock` and use `Clock.fixed(...)` in tests.
- External APIs: use stubs or mocks (Mockito, WireMock).
*PT: o resultado tem que ser sempre o mesmo. Para data, injete um `Clock` e use `Clock.fixed` no teste; para API externa, use stub ou mock.*
```java
// Bad
var isExpired = coupon.isExpired();           // uses LocalDate.now() internally

// Good
var clock = Clock.fixed(Instant.parse("2026-12-25T10:00:00Z"), ZoneOffset.UTC);
var isExpired = coupon.isExpired(clock);
```

### Self-validating
Every test must fail on its own when the behavior is wrong. Assert results and side effects, not just that "no exception was thrown".
*PT: o teste tem que quebrar sozinho quando o comportamento está errado. Confira o resultado com assertions; só "não deu exceção" não prova nada.*
```java
// Bad
@Test
void shouldCalculateTotal() {
    orderService.calculateTotal(order);
}

// Good
@Test
void shouldApplyTenPercentDiscountWhenTotalIsAbove500() {
    var order = OrderFixture.withTotal(600.00);

    var total = orderService.calculateTotal(order);

    assertThat(total).isEqualByComparingTo("540.00");
}
```

### Timely
Ignore. Write tests whenever it is most efficient during the task, but always before declaring the task done.
*PT: ignorado. A IA cria os testes quando for mais eficiente, mas sempre antes de dizer que terminou.*

## 3. Test Structure

- Use **Arrange / Act / Assert**. Separate the three blocks with one blank line. No comments (this is the only exception to the "no blank lines inside methods" rule in `code-standards.md`).
- **One concept per test.** Do not mix different behaviors in the same test. Test requirements, not implementation details.
- Name tests as `should<ExpectedResult>When<Condition>`.
*PT: estrutura AAA (preparar, executar, conferir) separada por uma linha em branco, um comportamento por teste e nome no formato `should...When...`.*
```java
// Bad: two behaviors in one test
@Test
void testCheckout() {
    assertThat(checkout.pay(validCard)).isEqualTo(APPROVED);
    assertThat(checkout.pay(expiredCard)).isEqualTo(REJECTED);
}

// Good
@Test
void shouldApprovePaymentWhenCardIsValid() {
    var card = CardFixture.valid();

    var result = checkout.pay(card);

    assertThat(result).isEqualTo(APPROVED);
}

@Test
void shouldRejectPaymentWhenCardIsExpired() {
    var card = CardFixture.expired();

    var result = checkout.pay(card);

    assertThat(result).isEqualTo(REJECTED);
}
```

## 4. Test Pyramid

Many unit tests, fewer integration tests, few E2E tests.

| Level | What | Tools | Location |
|---|---|---|---|
| Unit | one class/function, isolated | Backend: JUnit Jupiter (JUnit 5+), AssertJ, Mockito. Frontend: see `tests-frontend.md` | `backend/src/test/java`, `frontend/src/**/*.test.ts(x)` |
| Integration | pieces together (API + database) | `@SpringBootTest` + Testcontainers (real PostgreSQL, MinIO, Mailpit when needed) | `backend/src/test/java` (`*IT.java`) |
| E2E | critical user flows, end to end | Playwright (TypeScript), see `tests-frontend.md` | `e2e/` (repository root) |

- Backend and frontend must both have comprehensive tests.
- E2E covers only critical flows (e.g. login, checkout). Edge cases belong in unit tests.
*PT: muitos testes de unidade, menos de integração e poucos E2E. O E2E fica só para fluxos críticos; casos de borda vão nos testes de unidade. Detalhes do frontend e do E2E estão no `tests-frontend.md`.*

## 5. Commands

- Backend unit + integration: `cd backend && ./mvnw verify` (coverage report: `target/site/jacoco/index.html`)
- Frontend and E2E: see `tests-frontend.md`

## 6. EasyEscala critical tests (MANDATORY)

### Tenant and scope isolation
- For **every** endpoint that reads or changes tenant data, write an `*IT` that proves:
  - a user of company A cannot see or change data of company B;
  - a `MANAGER` of department A cannot read, edit, publish or approve anything of department B;
  - an `EMPLOYEE` only sees their own data.
- The denied case must return **404**, never 403 (see `api.md`).
*PT: são os testes mais importantes do sistema. Para cada endpoint: empresa A não vê empresa B, gestor do setor A não mexe no setor B, funcionário só vê a si mesmo. Acesso negado devolve 404.*

### Labor rule engine
- Each `ScheduleRule` has its own table-driven test class (`@ParameterizedTest` + `@MethodSource`): "given this month and these assignments, expect these violations".
- Mandatory cases: law transition dates (2026-12-15 → 2026-12-16 and 2027-12-15 → 2027-12-16), months with 28, 30 and 31 days, a shift crossing midnight, and the first days of a month that depend on the last 6 days of the previous one.
- Rules never read constants: tests build the `LaborPolicy`/`LaborAgreement` they need.
- The rule engine is pure Java: its tests run without Spring.
*PT: cada regra trabalhista tem testes tabelados, com casos obrigatórios nas viradas de lei, meses de 28/30/31 dias, turno que passa da meia-noite e virada de mês. O motor é Java puro, testado sem Spring.*

```java
@ParameterizedTest(name = "{0}")
@MethodSource("cases")
void shouldReportViolationsWhenWeeklyLimitIsExceeded(String description, MonthFixture month, List<RuleCode> expected) {
    var violations = rule.validate(month.schedule(), month.context());

    assertThat(violations).extracting(Violation::code).containsExactlyElementsOf(expected);
}
```
