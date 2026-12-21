# Code Standards

Follow these rules whenever you write or change code. If a rule must be broken, ask me first.
All code, names and identifiers are in English. Lines starting with *PT:* are short Portuguese notes for the human reader; never write Portuguese comments in code.

## 1. Size and Structure

### No comments
Code must explain itself through names. Only comment when absolutely necessary (e.g. a complex regex). No commented-out code.
*PT: o código se explica pelos nomes. Comentário só quando for indispensável (ex.: uma regex complexa). Nada de código comentado.*
```java
// Bad
// checks if the user is an adult
if (u.a() >= 18) { ... }

// Good
if (user.isAdult()) { ... }

// OK: a comment that explains something the code cannot
// E.164 phone number: + followed by 8 to 15 digits
private static final Pattern PHONE = Pattern.compile("^\\+[1-9]\\d{7,14}$");
```

### Files and classes: max 100 lines
Never create a file or class longer than 100 lines. Split it by responsibility.
*PT: nenhuma classe ou arquivo com mais de 100 linhas. Se crescer, divida por responsabilidade (validar, calcular, salvar, notificar).*
```java
// Bad: OrderService with validation, pricing, persistence and email (300 lines)

// Good
class OrderValidator { ... }
class OrderPricing { ... }
class OrderService { ... }       // orchestrates the classes above
class OrderNotifier { ... }
```

### Methods: max 30 lines
If the behavior is bigger, extract smaller methods with clear names.
*PT: método com no máximo 30 linhas. Passou disso, quebre em métodos menores com nomes que dizem o que fazem.*
```java
// Good
Order placeOrder(OrderRequest request) {
    validate(request);
    var order = buildOrder(request);
    applyDiscounts(order);
    return repository.save(order);
}
```

### Max 3 levels of nested if/else: use guard clauses
Validate invalid cases first and return (or throw) early.
*PT: no máximo 3 níveis de if/else. Trate primeiro os casos inválidos e saia cedo (early return); o caminho feliz fica no final, sem aninhamento.*
```java
// Bad
void withdraw(Account account, double amount) {
    if (account != null) {
        if (account.isActive()) {
            if (account.balance() >= amount) {
                account.debit(amount);
            }
        }
    }
}

// Good
void withdraw(Account account, double amount) {
    if (account == null) throw new IllegalArgumentException("Account is required");
    if (!account.isActive()) throw new InactiveAccountException(account.id());
    if (account.balance() < amount) throw new InsufficientBalanceException(account.id(), amount);
    account.debit(amount);
}
```

### Max 3 parameters: use a parameter object
*PT: no máximo 3 parâmetros. Se precisar de mais, agrupe num objeto (um `record`) e passe só ele.*
```java
// Bad
User createUser(String name, String email, String phone, LocalDate birthDate, String city) { ... }

// Good
record NewUser(String name, String email, String phone, LocalDate birthDate, String city) {}
User createUser(NewUser newUser) { ... }
```

### No blank lines inside methods
Blank lines are fine between class members and between functions, never inside a method body. If a method needs "sections", extract methods. Only exception: tests separate Arrange, Act and Assert with one blank line (see `tests.md`).
*PT: linha em branco pode entre métodos e membros da classe, nunca dentro de um método. Se o método "precisa de seções", ele está grande demais: extraia métodos. Exceção: nos testes, uma linha em branco separa Arrange, Act e Assert.*
```java
// Bad
double total(List<Item> items) {
    var subtotal = sum(items);

    var tax = subtotal * TAX_RATE;

    return subtotal + tax;
}

// Good
double total(List<Item> items) {
    var subtotal = sum(items);
    var tax = subtotal * TAX_RATE;
    return subtotal + tax;
}
```

### No magic numbers or strings: use constants
*PT: nada de número ou texto solto no código. Dê um nome (constante ou enum) para o valor explicar o que significa.*
```java
// Bad
if (attempts > 3) block(user);
if (status.equals("A")) { ... }

// Good
private static final int MAX_LOGIN_ATTEMPTS = 3;
if (attempts > MAX_LOGIN_ATTEMPTS) block(user);
if (status == Status.ACTIVE) { ... }
```

### Declare variables close to where they are used
*PT: declare a variável perto de onde ela é usada, não lá no começo do método.*
```java
// Bad
var discount = calculateDiscount(order);
validate(order);
notify(order.customer());
order.apply(discount);

// Good
validate(order);
notify(order.customer());
var discount = calculateDiscount(order);
order.apply(discount);
```

### Never put secrets in code
API keys, passwords and tokens come from environment variables. Locally they may live in a `.env` file, which must be in `.gitignore`.
*PT: chave de API, senha e token nunca ficam no código. Vêm de variáveis de ambiente; no seu PC podem ficar num `.env`, que nunca vai para o Git.*
```java
// Bad
private static final String API_KEY = "sk-123456";

// Good (plain Java)
var apiKey = System.getenv("API_KEY");
```
```yaml
# Good (Spring Boot, application.yml)
api:
  key: ${API_KEY}
```

## 2. Naming
*PT: o Java já tem convenções de nome; aqui ficam só as escolhas deste projeto.*

- Packages: reversed domain, lowercase: `br.com.easyescala` (modules: `br.com.easyescala.scheduling`, ...).
- Methods start with a verb: `calculateSalary()`, `findById()`.
- No obscure abbreviations: `totalAmount`, not `tAmt`.
- Booleans start with `is`, `has`, `can` or `should`: `isActive`, `hasPermission`.
- Exception classes end with `Exception`: `InsufficientBalanceException`.

## 3. Formatting
*PT: Java com 4 espaços; JavaScript/TypeScript com 2 (padrão do ecossistema). Linha com até 120 caracteres, sem `import ...*` e uma variável por linha.*

- Indentation: 4 spaces in Java, 2 spaces in JavaScript/TypeScript, JSON and YAML. Max line length: 120 characters.
- No wildcard imports (`import java.util.*;`). Remove unused imports.
- One variable declaration per line.

## 4. Good Practices

- Never return `null` for collections: return `List.of()`. Use `Optional<T>` for a single value that may be absent.
*PT: nunca devolva `null` no lugar de lista: devolva lista vazia. Para um valor que pode não existir, use `Optional`.*
```java
Optional<User> findByEmail(String email) { ... }
List<Order> findOrders(long userId) { return List.of(); }
```
- Prefer immutability: `record` for DTOs and simple data, `final` fields.
- Primitives (`int`, `double`, `boolean`) for local variables and calculations; wrappers only for `null`, collections or generics.
- Null-safe comparisons: `"ACTIVE".equals(status)` or `Objects.equals(a, b)`.
- Never leave a `catch` block empty. Throw specific exceptions with a clear message and context.
*PT: `catch` vazio esconde o erro. Lance uma exceção específica com mensagem clara e a causa original.*
```java
// Bad
try { file.read(); } catch (IOException e) { }

// Good
try { file.read(); }
catch (IOException e) { throw new ReportReadException("Could not read report " + path, e); }
```

## 5. Documentation and Tests

- Javadoc only for public APIs of a library or module (contract, parameters, exceptions). No other comments (see section 1).
*PT: Javadoc só para API pública de biblioteca ou módulo. Fora isso, sem comentários.*
- Tests: follow [tests.md](tests.md); for frontend and E2E, also [tests-frontend.md](tests-frontend.md).
- Language-specific rules: [java.md](java.md), [javascript-typescript.md](javascript-typescript.md), [api.md](api.md) for HTTP endpoints, and the `react-frontend` skill for React. When a specific file conflicts with this one, the specific file wins.
