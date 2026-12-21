# Java Backend Rules

Follow these rules whenever you write or change backend code. Also follow `code-standards.md`, `tests.md` and `folder-structure.md`.
All code, names and identifiers are in English. Lines starting with *PT:* are short Portuguese notes for the human reader; never write Portuguese comments in code.

## 1. Never block HTTP request threads with heavy work
- Blocking I/O (database, HTTP clients, files): enable virtual threads (Java 21+).
- CPU-heavy work (large calculations, reports, image processing): run it on a bounded executor with `@Async`, or in a background job, and return `202 Accepted` with a job id when it takes seconds.
- `CompletableFuture` always receives an explicit executor. Never use the common pool for application work.

*PT: virtual thread resolve espera (banco, rede), não cálculo. Cálculo pesado vai para um pool de threads limitado ou para um job em segundo plano, e a requisição responde na hora.*
```yaml
# application.yml (Spring Boot)
spring:
  threads:
    virtual:
      enabled: true
```
```java
// Bad: the request thread is busy for seconds
@GetMapping("/reports/{year}")
ReportResponse report(@PathVariable int year) { return reportService.calculate(year); }

// Good: heavy work on a dedicated, bounded executor
@Configuration
@EnableAsync
class AsyncConfig {
    @Bean
    Executor reportExecutor() {
        var executor = new ThreadPoolTaskExecutor();
        executor.setCorePoolSize(Runtime.getRuntime().availableProcessors());
        executor.setQueueCapacity(100);
        executor.setThreadNamePrefix("report-");
        return executor;
    }
}

@Async("reportExecutor")
public CompletableFuture<Report> calculate(int year) { ... }
```

## 2. Configuration from the environment, natively
Reference environment variables in `application.yml` with `${NAME}`. Bind them to a typed class. Never add a `.env` library. Never hardcode secrets or URLs.
*PT: o próprio framework lê as variáveis de ambiente. No arquivo de config vai `${NOME}`, e o código recebe tudo numa classe tipada. Senha no código, nunca.*
```yaml
# application.yml
spring:
  datasource:
    url: ${DB_URL}
    username: ${DB_USER}
    password: ${DB_PASSWORD}
payment:
  api-url: ${PAYMENT_API_URL}
  timeout: ${PAYMENT_TIMEOUT:5s}
```
```java
@ConfigurationProperties(prefix = "payment")
record PaymentProperties(URI apiUrl, Duration timeout) {}
```

## 3. Graceful shutdown
Enable graceful shutdown and set a timeout. Release resources (pools, clients, schedulers) in `@PreDestroy`.
*PT: ao desligar, o servidor para de aceitar requisições novas e termina as que estão em andamento. O que precisa ser fechado vai no `@PreDestroy`.*
```yaml
server:
  shutdown: graceful
spring:
  lifecycle:
    timeout-per-shutdown-phase: 30s
```
```java
@PreDestroy
void close() {
    exportClient.close();
}
```

## 4. Logging with SLF4J
Log only through SLF4J (or the project's adapter on top of it). Never use `System.out.println`, `System.err.println` or `e.printStackTrace()`. Use `{}` placeholders and pass the exception as the last argument. Never log passwords, tokens or personal data.
*PT: log só pelo SLF4J. Nada de `System.out`, `System.err` nem `printStackTrace`. Use `{}` na mensagem e passe a exceção por último, para sair o stack trace.*
```java
private static final Logger log = LoggerFactory.getLogger(OrderService.class);

// Bad
System.out.println("Order created: " + order.id());
catch (PaymentException e) { e.printStackTrace(); }

// Good
log.info("Order {} created for customer {}", order.id(), order.customerId());
catch (PaymentException e) { log.error("Payment failed for order {}", order.id(), e); }
```

## 5. Reproducible builds
- Commit the build wrapper: `mvnw` + `.mvn/` (Maven) or `gradlew` + `gradle/` (Gradle). Always run builds through it.
- Maven: fixed versions only. No version ranges (`[1.0,)`), no `LATEST`/`RELEASE`. Let the framework BOM manage versions it covers.
- Gradle: enable dependency locking and commit `gradle.lockfile`.
- Pin the Java version (`<maven.compiler.release>25</maven.compiler.release>` or a Gradle toolchain).
- Ask before adding a dependency.

*PT: o wrapper (`mvnw`/`gradlew`) vai para o Git e garante a mesma versão do Maven/Gradle. No Maven, versão sempre fixa; no Gradle, o `gradle.lockfile` versionado.*
```xml
<!-- Bad -->
<version>[2.0,)</version>

<!-- Good -->
<version>2.18.2</version>
```

## 6. Constructor injection, no circular dependencies
Inject dependencies through the constructor into `private final` fields. Never use `@Autowired` on fields. Never enable `spring.main.allow-circular-references`. If two services need each other, extract the shared logic into a third class or publish an event.
*PT: dependência entra pelo construtor, em campo `final`. Se dois services precisam um do outro, o desenho está errado: tire a parte comum para uma terceira classe ou use evento.*
```java
// Bad
@Service
class OrderService {
    @Autowired private PaymentService paymentService;
}

// Good
@Service
class OrderService {
    private final PaymentService paymentService;

    OrderService(PaymentService paymentService) {
        this.paymentService = paymentService;
    }
}
```

## 7. Transactions, validation and timeouts
- `@Transactional` goes on service methods, never on controllers or repositories you write. Use `readOnly = true` for queries.
- Validate input DTOs with Bean Validation (`@Valid`, `@NotBlank`, `@Positive`) at the controller.
- Every call to an external system (HTTP, queue) has a connect and read timeout.

*PT: transação no service; validação do que chega na API com `@Valid`; e toda chamada externa com timeout, senão uma API lenta trava suas threads.*
```java
record CreateOrderRequest(@NotNull Long customerId, @NotEmpty List<@Valid OrderItemRequest> items) {}

@PostMapping
OrderResponse create(@Valid @RequestBody CreateOrderRequest request) { ... }
```
