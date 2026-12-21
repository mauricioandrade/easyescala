# Tarefa 7: Segurança e sessão: login, logout, sessão, empresa ativa, troca de senha, bloqueio e rate limit

| Campo | Valor |
|---|---|
| Depende de | 4, 6 |
| Paralelizável | não |
| Requisitos | RF-10, RF-12, RF-13, RF-15 (troca), RF-16, RF-17 |
| Techspec | seções 3 (requisição autenticada), 5 (autenticação), 7, 8 |

## Objetivo

A API autentica com sessão no servidor e CSRF, monta o `AccessScope` a cada requisição, aplica bloqueio de login e rate limit, e expõe as rotas de `/api/v1/auth/**`.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/identity/web/SecurityConfig.java (regras por caminho para todas as rotas da entrega)
  - backend/src/main/java/br/com/easyescala/identity/web/v1/ (AuthControllerV1, LoginRequestV1, SessionV1, ActiveCompanyRequestV1, ChangePasswordRequestV1)
  - backend/src/main/java/br/com/easyescala/identity/service/ (AuthService, LoginAttemptPolicy, SessionTerminator)
  - backend/src/main/java/br/com/easyescala/identity/web/ActiveMembershipFilter.java
  - backend/src/main/java/br/com/easyescala/shared/ratelimit/RateLimitFilter.java
  - backend/src/test/java/br/com/easyescala/identity/ (AuthIT, AuthLockoutIT, ActiveCompanyIT, ChangePasswordIT, SessionTimeoutIT, RateLimitIT)
- **Alterar:**
  - backend/src/main/resources/application.yml (sessão de 8 h, cookie)
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. `SecurityConfig`: `csrf(c -> c.spa())`; sessão do Spring Session JDBC com cookie `SESSION` (httpOnly, `Secure` fora de dev, `SameSite=Lax`); `/api/v1/public/**`, `/api/v1/auth/login`, `/actuator/health` e `/v3/api-docs` liberados; `/api/v1/platform/**` só `platformAdmin`; o resto autenticado. 401/403 em Problem Details.
2. Login: `AuthService.login` em modo sistema; hash falso para e-mail inexistente; `LoginAttemptPolicy` (5 erros → `locked_until` + 15 min, zera no sucesso); mesma resposta `401 invalid-credentials` para todos os casos; troca o id da sessão; define a empresa ativa se houver uma só.
3. `ActiveMembershipFilter`: relê usuário e membership; inativo → invalida a sessão e devolve 401; preenche o `TenantContext` (platform admin = modo sistema) e limpa no `finally`.
4. `PUT /auth/active-company` (404 sem membership ativa) e `PUT /auth/password` (`PasswordPolicy` + `SessionTerminator` encerra as outras sessões).
5. `RateLimitFilter` (Bucket4j em memória, por IP): login 10/min e `/api/v1/public/**` 20/min; 429 com `Retry-After`.
6. Perfil de teste com timeout de sessão curto para o `SessionTimeoutIT`.

## Testes

- [x] AuthIT: login certo → 200 com SessionV1 e cookie; logout → sessão inválida; `GET /auth/session` sem login → 401; POST sem CSRF → 403
- [x] AuthLockoutIT: 5 erros e a 6ª tentativa com a senha certa → 401; depois de 15 min (Clock) entra; e-mail inexistente → mesma resposta
- [x] ActiveCompanyIT: usuário com A e B troca para B; empresa sem membership → 404
- [x] ChangePasswordIT: troca encerra a outra sessão; senha fraca → 422
- [x] SessionTimeoutIT: sessão expira após o timeout
- [x] RateLimitIT: 11º login no minuto → 429

## Critérios de pronto

- [x] RF-10, RF-12, RF-13, RF-16 atendidos
- [x] `SecurityConfig` cobre as rotas das próximas tarefas sem precisar ser alterado
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Spring Security 7: confira a API do `csrf().spa()` e do `HttpSessionSecurityContextRepository` com Spring Session. A sessão guarda só `userId` e `activeCompanyId`; papel e status vêm do banco a cada requisição.

**Feito (2026-12-21), notas para as próximas tarefas:**
- A sessão guarda só `userId` e `activeCompanyId` (`SessionAttributes`), mais o índice `PRINCIPAL_NAME` = userId, usado pelo `SessionTerminator` (`terminateAll(userId)` para a desativação da tarefa 9, `terminateAllExcept` na troca e na redefinição de senha).
- O `SecurityContext` não é salvo na sessão: o `ActiveMembershipFilter` remonta a autenticação a cada requisição. As autoridades são `ROLE_PLATFORM_ADMIN` ou `ROLE_<papel>` da membership **da empresa ativa**; sem empresa ativa, o usuário fica autenticado sem papel.
- Regras por caminho já prontas no `SecurityConfig`: `/api/v1/public/**` livre; `/api/v1/platform/**` só platform admin; `/api/v1/members/**`, `/invitations/**` e `/subscription/**` só `COMPANY_ADMIN` da empresa ativa; `/api/v1/notifications/**` qualquer papel de tenant; caminho não listado → negado. Rota nova fora desses prefixos exige mexer no `SecurityConfig`.
- O `csrf().spa()` do Spring Security 7.2 não grava o cookie sozinho: o `CsrfCookieFilter` faz isso. O frontend precisa de uma requisição GET (ex.: `GET /auth/session`) antes do primeiro POST, para receber o `XSRF-TOKEN`.
- `AuthService` usa `TenantContext.runAsSystem` por dentro: chame-o sem transação aberta.
- Testes de API: estenda `ApiIntegrationTest` e use `newClient()` (`ApiClient`: guarda o cookie, manda o CSRF e usa um IP aleatório, para o rate limit não vazar entre testes). `IdentityFixture` cria usuário (senha `IdentityFixture.PASSWORD`) e membership; `clock.advance(...)` (`MutableClock`) avança o relógio da aplicação e volta ao normal depois de cada teste.
- Cookie `Secure` vem de `SESSION_COOKIE_SECURE` (padrão `true`; `.env.example` usa `false` em dev).
- O timeout da sessão (8 h) é testado de verdade, voltando o `last_access_time` no banco, sem perfil de teste com timeout curto.
