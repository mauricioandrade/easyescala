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

- [ ] AuthIT: login certo → 200 com SessionV1 e cookie; logout → sessão inválida; `GET /auth/session` sem login → 401; POST sem CSRF → 403
- [ ] AuthLockoutIT: 5 erros e a 6ª tentativa com a senha certa → 401; depois de 15 min (Clock) entra; e-mail inexistente → mesma resposta
- [ ] ActiveCompanyIT: usuário com A e B troca para B; empresa sem membership → 404
- [ ] ChangePasswordIT: troca encerra a outra sessão; senha fraca → 422
- [ ] SessionTimeoutIT: sessão expira após o timeout
- [ ] RateLimitIT: 11º login no minuto → 429

## Critérios de pronto

- [ ] RF-10, RF-12, RF-13, RF-16 atendidos
- [ ] `SecurityConfig` cobre as rotas das próximas tarefas sem precisar ser alterado
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

Spring Security 7: confira a API do `csrf().spa()` e do `HttpSessionSecurityContextRepository` com Spring Session. A sessão guarda só `userId` e `activeCompanyId`; papel e status vêm do banco a cada requisição.
