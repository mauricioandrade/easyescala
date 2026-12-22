# Techspec: Fundação (empresas, acesso e período de teste)

| Campo | Valor |
|---|---|
| PRD | `tasks/prd-fundacao/prd.md` |
| Status | Aprovada |
| Data | 2026-12-21 |

## 1. Resumo técnico

Monolito modular Spring Boot 4.2 (Java 25) com Spring Modulith. Esta entrega cria o esqueleto do repositório (backend, frontend PWA, e2e e docker-compose) e os módulos `shared`, `identity`, `company`, `billing`, `notification` e `platform`. A sessão fica no servidor (Spring Session JDBC, cookie httpOnly + CSRF). O isolamento tem duas barreiras: filtro por `companyId` nos repositórios, a partir do `AccessScope`, e Row-Level Security no PostgreSQL, com o app conectado num usuário sem privilégio. E-mails e avisos saem por eventos de módulo publicados depois do commit e guardados no registro de eventos do Modulith, com nova tentativa em caso de falha. Um job diário cuida dos avisos e da suspensão do teste.

## 2. Análise do código atual

- **Módulos afetados:** nenhum código existe ainda (repositório só com regras, visão e PRD). Tudo é novo.
- **Código parecido para seguir como referência:** não há. Esta entrega **define** as referências: o primeiro controller, service, repositório, IT de isolamento e tela viram o padrão das próximas.
- **Padrões do projeto que se aplicam:** `AGENTS.md`, `.agents/rules/` (`code-standards`, `java`, `api` §7, `folder-structure`, `domain` §2 e §6–7, `tests` §6, `javascript-typescript`, `tests-frontend`) e a skill `react-frontend`.

## 3. Arquitetura

### Módulos e dependências permitidas

```mermaid
graph LR
  platform --> company
  platform --> billing
  platform --> identity
  identity --> company
  identity --> notification
  billing --> identity
  billing --> notification
  company
  notification
  shared
```

Todos podem usar `shared`, e `shared` não importa nenhum módulo. Sem ciclos (garantido por `ModularityTest`).

| Módulo | Estilo | Responsabilidade nesta entrega |
|---|---|---|
| `shared` | utilitários | `AccessScope`/`TenantContext`, ligação do tenant com a conexão (RLS), handler global de Problem Details, `Clock`, validador de CNPJ, rate limit, auditoria (`AuditLog`) |
| `identity` | camadas | usuários, login/logout, sessão e empresa ativa, convites, redefinição de senha, aceite de termos, membros (admins), bootstrap do platform admin, Spring Security |
| `company` | camadas | empresa, unidade e setor padrão; `CompanyDirectory` (nome da empresa para outros módulos) |
| `billing` | camadas | assinatura, histórico, job do teste, barreira de somente leitura |
| `notification` | camadas | avisos no app e envio de e-mail (porta `EmailSender`, adaptador SMTP) |
| `platform` | camadas | casos de uso do `PLATFORM_ADMIN`: orquestra `company` + `billing` + `identity` (criar empresa, listar, alterar assinatura) |

> `notification` e `platform` são módulos novos em relação à lista da visão §8.1. `notification` materializa a porta `NotificationSender` da visão §10.1. `platform` evita o ciclo `company ↔ identity` (criar empresa precisa de convite, e o convite precisa do nome da empresa). O `folder-structure.md` é atualizado na tarefa de esqueleto.

### Requisição autenticada

```mermaid
sequenceDiagram
  participant B as Navegador
  participant F as Filtros (Security)
  participant C as Controller
  participant S as Service
  participant DB as PostgreSQL (RLS)
  B->>F: cookie SESSION + X-XSRF-TOKEN
  F->>F: RateLimitFilter (rotas públicas e login)
  F->>F: Spring Session carrega o principal (userId, activeCompanyId)
  F->>F: ActiveMembershipFilter: membership ainda ativa? monta AccessScope
  F->>F: SubscriptionWriteGuardFilter: empresa SUSPENDED e método de escrita? recusa
  F->>C: TenantContext preenchido
  C->>S: DTO validado
  S->>DB: conexão recebe app.company_id / app.bypass_rls
  DB-->>S: só linhas da empresa
```

### Ligação do tenant com o banco (RLS)

- `TenantAwareDataSource` (shared) embrulha o `HikariDataSource`. Em cada `getConnection()`, executa `select set_config('app.company_id', ?, false), set_config('app.bypass_rls', ?, false)` com os valores do `TenantContext` (vazio e `off` quando não há contexto). Cada checkout sobrescreve os valores do anterior.
- O `TenantContext` é preenchido pelo `ActiveMembershipFilter` **antes** de qualquer transação, e limpo no `finally`.
- **Modo sistema** (`TenantContext.runAsSystem(...)`, `bypass_rls = on`): usado só no login e nas rotas públicas (buscar usuário, memberships e convite pelo token), no job do teste, no bootstrap e nas requisições do platform admin. Fora desse modo e sem empresa ativa, as políticas não devolvem nenhuma linha (falha fechada).

### Eventos (depois do commit, com registro e nova tentativa)

| Evento | Publicado por | Ouvido por | Ação |
|---|---|---|---|
| `InvitationIssued(invitationId)` | identity (criar, reenviar) | identity `InvitationMailer` | gera o token, grava só o hash, envia o e-mail por `EmailSender` |
| `PasswordResetRequested(userId)` | identity | identity `PasswordResetMailer` | idem, com validade de 1 h |
| `TrialMilestoneReached(companyId, milestone)` | billing (job) | notification | aviso no app + e-mail para cada admin ativo |
| `SubscriptionChanged(...)` | billing | (sem ouvinte agora) | ponto de extensão |

O token **nunca** vai no evento: o registro de eventos é persistido, então o token nasce no ouvinte. Se o envio falhar, a nova tentativa gera outro token e invalida o anterior.

## 4. Modelo de dados

Migrations Flyway em `backend/src/main/resources/db/migration/`. Todas as tabelas com `company_id` têm RLS habilitado e forçado, com a política:

```sql
USING (current_setting('app.bypass_rls', true) = 'on'
       OR company_id = nullif(current_setting('app.company_id', true), '')::uuid)
WITH CHECK (mesma expressão)
```

Papéis do banco (criados pelo script de init do container, fora do Flyway): `easyescala_owner` (dono das tabelas, usado pelo Flyway) e `easyescala_app` (só DML, sem `BYPASSRLS`, usado pela aplicação). Numeração das migrations segue a ordem de execução das tarefas (V1 grants, V2 auditoria, V3 empresa, V4 avisos, V5 identidade + sessão + eventos, V6 assinatura). A migration `V1` concede os privilégios e `ALTER DEFAULT PRIVILEGES` para o `easyescala_app`.

| Migration | Tabela | Campos principais | Restrições / índices | RLS |
|---|---|---|---|---|
| V1 | (grants e funções auxiliares) | — | — | — |
| V3 | `companies` | `id uuid`, `cnpj varchar(14)`, `legal_name varchar(150)`, `trade_name varchar(150)`, `state varchar(2)` (CHECK de 2 letras maiúsculas), `city varchar(120)`, `created_at timestamptz`, `version bigint` | `unique(cnpj)` | sim (por `id`) |
| V3 | `establishments` | `id`, `company_id`, `name`, `is_default bool`, `created_at` | FK companies; `unique(company_id) where is_default` | sim |
| V3 | `departments` | `id`, `company_id`, `establishment_id`, `name`, `is_default bool`, `created_at` | FK; `unique(establishment_id) where is_default` | sim |
| V5 | `users` | `id`, `email varchar(254)`, `name varchar(150)`, `password_hash varchar(100) null`, `platform_admin bool`, `status` (`ACTIVE`/`DISABLED`), `failed_login_attempts int`, `locked_until timestamptz null`, `password_changed_at`, `created_at`, `version` | `unique(lower(email))` | não (global) |
| V5 | `memberships` | `id`, `company_id`, `user_id`, `role` (`COMPANY_ADMIN`/`MANAGER`/`EMPLOYEE`), `status` (`ACTIVE`/`INACTIVE`), `created_at`, `deactivated_at`, `deactivated_by` | `unique(company_id, user_id)`; índice `(user_id)` | sim |
| V5 | `invitations` | `id`, `company_id`, `email`, `name`, `role`, `status` (`PENDING`/`ACCEPTED`/`EXPIRED`/`REVOKED`), `token_hash varchar(64) null`, `token_expires_at`, `invited_by null`, `accepted_user_id null`, `created_at`, `updated_at` | `unique(token_hash)`; `unique(company_id, lower(email)) where status = 'PENDING'` | sim |
| V5 | `password_reset_tokens` | `id`, `user_id`, `token_hash varchar(64)`, `expires_at`, `used_at null`, `created_at` | `unique(token_hash)` | não |
| V5 | `terms_acceptances` | `id`, `user_id`, `terms_version`, `privacy_version`, `accepted_at` | índice `(user_id)` | não |
| V6 | `subscriptions` | `id`, `company_id`, `plan varchar(50)`, `max_active_employees int`, `status` (`TRIAL`/`ACTIVE`/`PAST_DUE`/`SUSPENDED`/`CANCELLED`), `trial_ends_on date`, `notes text`, `updated_at`, `version` | `unique(company_id)`; `check(max_active_employees > 0)` | sim |
| V6 | `subscription_history` | `id`, `company_id`, `changed_by uuid null` (null = sistema), `changed_at`, `changes jsonb` (`{campo: {from, to}}`), `note text` | índice `(company_id, changed_at desc)` | sim |
| V6 | `trial_notifications` | `company_id`, `milestone` (`D7`/`D1`), `sent_at` | `pk(company_id, milestone)` (idempotência) | sim |
| V4 | `notifications` | `id`, `company_id`, `user_id`, `type`, `title`, `body`, `created_at`, `read_at null` | índice `(user_id, read_at)` | sim |
| V2 | `audit_events` | `id`, `company_id null`, `actor_user_id null`, `type`, `target_id`, `payload jsonb`, `occurred_at` | append-only (sem UPDATE/DELETE para `easyescala_app`) | sim (com `company_id` nulo visível só no modo sistema) |
| V5 | `spring_session`, `spring_session_attributes` | schema oficial do Spring Session JDBC para PostgreSQL | índice por `principal_name` | não |
| V5 | `event_publication` | schema oficial do Spring Modulith JDBC | — | não |

Decisões do modelo:
- `PLATFORM_ADMIN` é `users.platform_admin`, não uma `membership`: ele não pertence a nenhuma empresa.
- `trial_ends_on` = data de criação + `trialDays` (fuso `America/Sao_Paulo`). A empresa é suspensa no primeiro dia **depois** de `trial_ends_on`.
- O plano é texto livre + limite numérico (questão em aberto do PRD sobre catálogo de planos); trocar para um catálogo depois é uma migration nova.
- CNPJ guardado sem máscara, em maiúsculas, aceitando o **CNPJ alfanumérico** (IN RFB 2.229/2024, emitido desde jul/2026): 12 caracteres `[0-9A-Z]` + 2 dígitos verificadores, calculados com o valor `ASCII - 48`.

## 5. Contratos de API

Convenções de `api.md` §7: erros em Problem Details, tenant vindo da sessão, 404 fora do escopo, `ETag`/`If-Match` onde marcado, paginação `page/size/sort`. Todas as rotas mutáveis exigem o header CSRF (`X-XSRF-TOKEN`). DTOs com sufixo `V1`.

### Autenticação e sessão (`identity`)

| Método | Rota | Entrada | Saída (sucesso) | Erros |
|---|---|---|---|---|
| GET | `/api/v1/auth/session` | — | `200 SessionV1 { user{id,name,email,platformAdmin}, memberships[{companyId,companyName,role}], activeCompanyId? }` | `401` |
| POST | `/api/v1/auth/login` | `{ email, password }` | `200 SessionV1` (empresa ativa definida se houver só uma) | `400`, `401 invalid-credentials` (mesma resposta para e-mail inexistente, senha errada e conta bloqueada), `429` |
| POST | `/api/v1/auth/logout` | — | `204` | — |
| PUT | `/api/v1/auth/active-company` | `{ companyId }` | `200 SessionV1` | `404` (sem membership ativa) |
| PUT | `/api/v1/auth/password` | `{ currentPassword, newPassword }` | `204` (encerra as outras sessões) | `400`, `422 weak-password`, `422 wrong-current-password` |

### Rotas públicas (`identity`, com rate limit)

| Método | Rota | Entrada | Saída (sucesso) | Erros |
|---|---|---|---|---|
| GET | `/api/v1/public/invitations/{token}` | — | `200 { companyName, inviteeName, existingAccount }` | `404 invitation-invalid`, `410 invitation-expired` |
| POST | `/api/v1/public/invitations/{token}/accept` | `{ password?, acceptTerms, termsVersion, privacyVersion }` | `200 SessionV1` (logado) | `400`, `401` (conta existente sem login com o mesmo e-mail), `404`, `410`, `422 weak-password`, `422 terms-not-accepted`, `422 outdated-terms-version` |
| POST | `/api/v1/public/password-resets` | `{ email }` | `202` (sempre) | `400`, `429` |
| GET | `/api/v1/public/password-resets/{token}` | — | `204` | `404` (inválido, usado ou expirado) |
| POST | `/api/v1/public/password-resets/{token}` | `{ newPassword }` | `204` | `404`, `422 weak-password` |

### Admin da empresa (tenant, `COMPANY_ADMIN`)

| Método | Rota | Entrada | Saída (sucesso) | Erros |
|---|---|---|---|---|
| GET | `/api/v1/members?role=COMPANY_ADMIN&status=` | paginação | `200 Page<MemberV1 { id, userId, name, email, role, status }>` | — |
| PATCH | `/api/v1/members/{id}` | `{ status: ACTIVE \| INACTIVE }` | `200 MemberV1` | `404`, `422 last-active-admin`, `422 cannot-deactivate-self` |
| GET | `/api/v1/invitations?status=` | paginação | `200 Page<InvitationV1 { id, name, email, role, status, createdAt, expiresAt }>` | — |
| POST | `/api/v1/invitations` | `{ name, email, role }` (nesta entrega só `COMPANY_ADMIN`) | `201 InvitationV1` | `400`, `409 invitation-pending`, `409 already-member`, `422 role-not-allowed` |
| POST | `/api/v1/invitations/{id}/resend` | — | `200 InvitationV1` | `404`, `422 invitation-not-pending` |
| DELETE | `/api/v1/invitations/{id}` | — | `204` (`REVOKED`) | `404`, `422 invitation-not-pending` |
| GET | `/api/v1/subscription` | — | `200 { status, plan, maxActiveEmployees, trialEndsOn, trialDaysLeft? }` | — |
| GET | `/api/v1/notifications?unread=true` | paginação | `200 Page<NotificationV1>` | — |
| POST | `/api/v1/notifications/{id}/read` | — | `204` | `404` |

### Platform admin (`platform`, só `users.platform_admin`)

| Método | Rota | Entrada | Saída (sucesso) | Erros |
|---|---|---|---|---|
| GET | `/api/v1/platform/companies?status=&q=` | paginação; `q` busca razão social, nome fantasia ou CNPJ | `200 Page<CompanySummaryV1 { id, cnpj, legalName, tradeName, status, plan, maxActiveEmployees, trialEndsOn, activeEmployees, firstAdminInvitationStatus }>` | — |
| POST | `/api/v1/platform/companies` | `{ cnpj, legalName, tradeName, state, city, plan, maxActiveEmployees, trialDays (padrão 30), admin{name,email} }` | `201 CompanyDetailV1` + `Location` | `400` (inclui CNPJ inválido), `409 cnpj-already-registered` |
| GET | `/api/v1/platform/companies/{id}` | — | `200 CompanyDetailV1` + `ETag` (versão da assinatura) | `404` |
| PATCH | `/api/v1/platform/companies/{id}/subscription` | `If-Match`; `{ plan?, maxActiveEmployees?, trialEndsOn?, status?, note }` (`note` obrigatória) | `200 CompanyDetailV1` + `ETag` | `400`, `404`, `412`, `428` |
| GET | `/api/v1/platform/companies/{id}/subscription-history` | paginação | `200 Page<SubscriptionChangeV1 { changedAt, changedBy?, changes, note }>` | `404` |
| POST | `/api/v1/platform/companies/{id}/admin-invitation/resend` | — | `200 InvitationV1` | `404`, `422 invitation-not-pending` |

`activeEmployees` vem da porta `ActiveEmployeeCounter` (billing). Nesta entrega a implementação devolve 0; o módulo `workforce` vai implementá-la no PRD de cadastros.

### Barreira de somente leitura

Para empresa `SUSPENDED` ou `CANCELLED`, qualquer `POST/PUT/PATCH/DELETE` com empresa ativa devolve `403` com `type .../subscription-suspended` e a mensagem "Assinatura suspensa. Fale com o suporte." Ficam liberados: `/api/v1/auth/**`, `/api/v1/public/**` e `POST /api/v1/notifications/{id}/read`.

## 6. Frontend

- **Base:** Vite + React + TypeScript (strict), Tailwind + shadcn/ui, React Router, TanStack Query, React Hook Form + Zod, `vite-plugin-pwa`. Tipos da API gerados por `openapi-typescript` em `src/types/api.ts` (`npm run generate:api`). Em dev, o proxy do Vite manda `/api` para `localhost:8080` (mesma origem para o cookie).
- **Telas novas (`views/`):**
  - `LoginView`, `SelectCompanyView`, `ForgotPasswordView`, `ResetPasswordView`
  - `AcceptInvitationView` (conta nova cria a senha; conta existente pede login e depois aceita)
  - `TermsView`, `PrivacyView` (texto estático com versão; conteúdo provisório até a questão em aberto ser resolvida)
  - `PlatformCompanyListView`, `PlatformCompanyCreateView`, `PlatformCompanyDetailView` (assinatura, edição e histórico)
  - `AdminMembersView` (admins e convites)
  - `HomeView` (placeholder do admin da empresa)
  - `NotFoundView`
- **Componentes:** `AppShell` (layout + menu por papel), `TrialBanner`, `NotificationBell`, `RequireAuth`, `RequirePlatformAdmin`, `RequireActiveCompany`, `PasswordField` (com as regras visíveis), `StatusBadge`, `ProblemAlert`, `DataTable` com paginação, além de `components/ui/` do shadcn.
- **Estados:** todas as listas e telas com carregando, vazio, erro e sucesso (ex.: lista de empresas vazia com "Cadastrar a primeira empresa").
- **Services:** `apiClient.ts` (fetch com `credentials: "include"`, header CSRF lido do cookie `XSRF-TOKEN`, conversão de Problem Details em `ApiError`), `authService`, `invitationService`, `passwordResetService`, `memberService`, `subscriptionService`, `notificationService`, `platformCompanyService`.
- **Hooks:** `useSession`, `useLogin`, `useLogout`, `useSwitchCompany`, `useInvitation`, `useAcceptInvitation`, `useMembers`, `useInvitations`, `useSubscription`, `useNotifications`, `usePlatformCompanies`, `usePlatformCompany`, `useUpdateSubscription`.
- **Validação de formulário:** os esquemas Zod espelham só o formato (campos obrigatórios, e-mail, tamanho mínimo da senha, formato do CNPJ). A regra final é sempre do backend (lista de senhas comuns, dígito do CNPJ, duplicidade).

## 7. Decisões técnicas

| Decisão | Por quê | Alternativa descartada |
|---|---|---|
| Sessão no servidor com Spring Session JDBC, cookie `SESSION` httpOnly, `Secure`, `SameSite=Lax`, timeout de 8 h | Atende direto a expiração por inatividade (RF-13), o encerramento das outras sessões (RF-15, via `FindByIndexNameSessionRepository` por `userId`) e a desativação imediata; sem Redis na VPS | JWT + refresh rotativo: precisa de tabela de refresh e não derruba na hora quem foi desativado |
| `ActiveMembershipFilter` relê a membership (e o status do usuário) a cada requisição | A desativação vale na próxima requisição (RF-08), e o papel nunca fica velho na sessão; custo de 1 consulta indexada | Confiar no papel gravado na sessão |
| CSRF no modo SPA do Spring Security 7 (`csrf(c -> c.spa())`, cookie `XSRF-TOKEN` legível + header) | Padrão oficial para SPA com cookie de sessão | Desligar CSRF ou usar token em `localStorage` |
| RLS desde a primeira migration, app em usuário sem privilégio, contexto por `set_config` no checkout da conexão | Segunda barreira contra vazamento; colocar depois em dezenas de tabelas sai mais caro | Só filtro na aplicação; filtro do Hibernate (`@Filter`) |
| `set_config(..., false)` no checkout, em vez de `SET LOCAL` por transação | Funciona com qualquer acesso (JPA, JDBC, Spring Session), sem depender de transação; o próximo checkout sempre sobrescreve | `SET LOCAL` num aspecto de transação: não cobre leituras fora de transação |
| Módulo `platform` orquestra a criação da empresa numa única transação (company + subscription + invitation) | Evita o ciclo `company ↔ identity`; o cadastro é tudo ou nada | Colocar a orquestração em `company` (cria ciclo) |
| Token gerado no ouvinte do evento, nunca no evento | O registro de eventos é persistido, e o token em claro não pode ir para o banco | Token no payload do evento |
| E-mail em texto simples por `JavaMailSender` atrás da porta `EmailSender` | Sem dependência de template; HTML pode vir depois sem mudar quem chama | Thymeleaf para e-mail agora |
| Bloqueio de login por usuário (5 erros → 15 min) + rate limit por IP com Bucket4j em memória | O bloqueio protege a conta; o rate limit protege as rotas públicas; uma instância só na VPS, a Cloudflare fica como camada extra | Rate limit só na Cloudflare; Redis |
| Senha: 10 a 64 caracteres, fora da lista de 10 mil senhas mais comuns (arquivo em `resources`, comparação sem diferenciar maiúsculas), BCrypt via `DelegatingPasswordEncoder` | OWASP ASVS; BCrypt já vem no Spring Security, sem dependência nova; o limite de 64 evita o corte de 72 bytes do BCrypt | Argon2 (exige BouncyCastle); regras de composição (maiúscula/símbolo), que a OWASP não recomenda |
| Login com e-mail inexistente compara a senha com um hash falso | Tempo de resposta igual, para não revelar quais e-mails existem | Responder logo |
| Job diário às 06:00 (`America/Sao_Paulo`) com `@Scheduled` e idempotência por `trial_notifications` + checagem de status | Instância única; rodar duas vezes não duplica aviso nem suspensão | ShedLock / Quartz |
| Platform admin inicial criado no startup a partir de `EASYESCALA_BOOTSTRAP_ADMIN_EMAIL`/`_PASSWORD`, só se não existir nenhum | Sem tela pública (RF-25); idempotente | Script SQL manual |
| Versões de termos em config (`easyescala.legal.terms-version`, `privacy-version`), conferidas no aceite | O frontend mostra a versão vigente e o backend recusa versão antiga (`422 outdated-terms-version`) | Termos guardados no banco |
| Spring Modulith com registro de eventos JDBC e `ModularityTest` | Fronteiras verificadas em teste; eventos depois do commit com nova tentativa | Pacotes soltos sem verificação |
| Virtual threads ligadas; os ouvintes assíncronos rodam nelas | O trabalho é I/O (SMTP, banco) | Pool de threads fixo |

## 8. Segurança e privacidade

- **Autenticação:** sessão no servidor; cookie `SESSION` httpOnly, `Secure` (fora de dev) e `SameSite=Lax`; CSRF em toda rota mutável; o id da sessão muda no login (proteção contra fixação). Logout invalida a sessão.
- **Autorização:** `/api/v1/platform/**` só para `platformAdmin`; as rotas de tenant exigem empresa ativa + membership ativa com o papel certo (`@PreAuthorize` com o papel do `AccessScope`). Recurso de outra empresa → 404.
- **Isolamento:** repositórios sempre com `companyId` do `AccessScope` (`findByIdAndCompanyId`) + RLS. O `companyId` nunca é lido da URL ou do corpo nas rotas de tenant.
- **Tokens:** 32 bytes de `SecureRandom`, em Base64URL; no banco só o SHA-256 em hex; uso único; convite vale 72 h, redefinição 1 h; reenvio e nova tentativa invalidam o token anterior.
- **Enumeração:** login, "esqueci a senha" e convite inválido não revelam se o e-mail existe.
- **Rate limit (Bucket4j, por IP):** login 10/min; `/api/v1/public/**` 20/min. Resposta `429` com `Retry-After`. O IP vem do `X-Forwarded-For` só quando `server.forward-headers-strategy` estiver configurado (atrás do Caddy/Cloudflare).
- **LGPD:** aceite de termos com versão e data; logs sem senha, token, cookie nem e-mail completo (mascarado `m***@dominio`); auditoria append-only de convites (criado, reenviado, cancelado, aceito), desativação/reativação de membros e mudanças de assinatura.
- **Entrada:** Bean Validation em todos os DTOs (e-mail, tamanhos, UF com 2 letras, `maxActiveEmployees > 0`, `trialDays` de 1 a 365).
- **Headers:** os padrões do Spring Security (HSTS fora de dev, `X-Content-Type-Options`, `frame-options DENY`).

## 9. Estratégia de testes

| Nível | O que cobrir | Ferramenta |
|---|---|---|
| Unitário | `CnpjValidator` (numérico e alfanumérico, DV inválido); `PasswordPolicy`; `TokenGenerator`/hash; política de bloqueio de login; cálculo do teste (dias restantes, marcos D7/D1, data de suspensão) com `Clock.fixed` nas viradas de dia; mapeamento de Problem Details | JUnit 5, AssertJ, Mockito |
| Integração | Cada endpoint da seção 5 com caminho feliz e erros; fluxos completos de convite (conta nova e conta existente), login/bloqueio, redefinição (encerra as outras sessões), desativação (derruba a sessão), job do teste (idempotência), barreira de somente leitura, rate limit `429` | `@SpringBootTest` + MockMvc + Testcontainers PostgreSQL (app conectado como `easyescala_app`); `EmailSender` falso que captura as mensagens |
| Isolamento (obrigatório) | `TenantIsolationIT`: para cada rota de tenant, um admin da empresa A tentando ler/alterar recursos de B → 404; admin de empresa em `/platform/**` → 404 (alterado em cadastros-estrutura-pessoas, visão §57); `RlsIT`: consulta JDBC direta com o contexto de A não vê linhas de B, e sem contexto não vê nada | Testcontainers |
| Modularidade | `ApplicationModules.of(EasyEscalaApplication.class).verify()` | Spring Modulith Test |
| Frontend | services com MSW; hooks com `renderHook`; telas com os 4 estados; formulários (validação, erro do servidor exibido no campo); guards de rota | Vitest, Testing Library, MSW |
| E2E | Fluxo principal: platform admin cria empresa → convite lido na API do Mailpit → aceite → admin logado → convida outro admin → logout. Mais: esqueci a senha ponta a ponta | Playwright |

Cobertura mínima de 80% (JaCoCo e Vitest), como manda `tests.md`.

## 10. Dependências

Aprovadas pelo usuário em 2026-12-21. As versões vêm dos BOMs (Spring Boot 4.2.1 e Spring Modulith compatível, escolhidos pelo start.spring.io); as que estiverem fora de BOM ficam fixas no `pom.xml`/`package.json` na tarefa de esqueleto.

**Backend:** `spring-boot-starter-web`, `-security`, `-data-jpa`, `-validation`, `-mail`, `-actuator`, `flyway-core` + `flyway-database-postgresql`, `postgresql`, `spring-session-jdbc`, `spring-modulith-starter-core` + `-starter-jpa`/`-starter-jdbc` (registro de eventos), `springdoc-openapi-starter-webmvc-ui`, `bucket4j` (core, em memória); testes: `spring-boot-starter-test`, `spring-security-test`, `spring-modulith-starter-test`, `testcontainers` (postgresql, junit-jupiter); plugin JaCoCo.

**Frontend:** `react`, `react-dom`, `react-router`, `@tanstack/react-query`, `react-hook-form`, `zod`, `react-error-boundary` (aprovada em 2026-12-21, regra 16 da `react-frontend`), `@hookform/resolvers`, `tailwindcss`, shadcn/ui (componentes copiados + `class-variance-authority`, `clsx`, `tailwind-merge`, `lucide-react`, `@radix-ui/*` conforme o componente), `date-fns`, `vite-plugin-pwa`, `openapi-typescript`; dev: `vitest`, `@vitest/coverage-v8`, `@testing-library/react`, `@testing-library/user-event`, `@testing-library/jest-dom`, `jsdom`, `msw`, ESLint + `eslint-plugin-react-hooks`.

**E2E:** `@playwright/test`.

**Infra (docker-compose):** `postgres:18` (com script de init dos papéis), `axllent/mailpit`. O MinIO só entra no PRD de atestados.

**Dados:** as 10 mil senhas mais comuns **com 10 a 64 caracteres** (filtradas da lista `xato-net-10-million-passwords-1000000` do SecLists, licença MIT) em `backend/src/main/resources/security/common-passwords.txt`. A lista "10k-most-common" tinha só 51 senhas com 10+ caracteres, inútil depois da regra de tamanho.

## 11. Riscos técnicos

| Risco | Impacto | Mitigação |
|---|---|---|
| `set_config` no checkout não roda em alguma conexão (ex.: conexão aberta antes do filtro) | Alto | Falha fechada (sem contexto = 0 linhas); `RlsIT` + ITs de isolamento; o filtro roda antes de qualquer acesso ao banco |
| Spring Session JDBC acessa o banco antes do tenant estar definido | Baixo | As tabelas de sessão não têm RLS |
| Ouvintes assíncronos rodando sem `TenantContext` | Médio | Os ouvintes usam `runAsSystem` de forma explícita e filtram pelo `companyId` do evento |
| CSRF + cookie entre Vite (5173) e API (8080) | Médio | Proxy do Vite (mesma origem em dev); Caddy na mesma origem em prod |
| Spring Boot 4.2 / Spring Security 7 / Modulith 2 recentes, com APIs que mudaram em relação a material antigo | Médio | Seguir a documentação oficial da versão; fixar versões; ITs cobrindo segurança |
| Job do teste e o fuso | Alto | `Clock` injetado, testes nas viradas, cron com `zone = "America/Sao_Paulo"` |
| Bucket4j em memória zera no restart | Baixo | Aceitável com uma instância; o bloqueio por usuário fica no banco |

## 12. Rastreabilidade

| Requisito do PRD | Onde é atendido |
|---|---|
| RF-01 | `POST /api/v1/platform/companies` → `platform.CompanyOnboardingService`; `CnpjValidator`; `PlatformCompanyCreateView`; `PlatformCompanyIT` |
| RF-02 | `company.CompanyService.create` cria a unidade e o setor padrão; `CompanyServiceIT` |
| RF-03 | `invitations` + `InvitationIssued` → `InvitationMailer`; validade de 72 h; `InvitationFlowIT` |
| RF-04 | `GET /api/v1/public/invitations/{token}`; `AcceptInvitationView` |
| RF-05 | `POST .../accept` + `terms_acceptances`; `TermsView`/`PrivacyView`; `InvitationFlowIT` |
| RF-06 | `existingAccount` + aceite autenticado; `InvitationExistingAccountIT` |
| RF-07 | `GET/POST /api/v1/invitations`, `/resend`, `DELETE`; `AdminMembersView`; `InvitationAdminIT` |
| RF-08 | `PATCH /api/v1/members/{id}`; revoga convites pendentes, apaga sessões, `ActiveMembershipFilter`; `MemberDeactivationIT` |
| RF-09 | `422 last-active-admin` em `MemberService`; `MemberDeactivationIT` |
| RF-10 | `POST /auth/login`, `/auth/logout`, `GET /auth/session`; `LoginView`; `AuthIT` |
| RF-11 | `PasswordPolicy` + `common-passwords.txt`; `PasswordField`; `PasswordPolicyTest` |
| RF-12 | `users.failed_login_attempts/locked_until`; `LoginAttemptPolicy`; `AuthLockoutIT` |
| RF-13 | timeout de 8 h do Spring Session; `SessionTimeoutIT` (com timeout curto no perfil de teste) |
| RF-14 | `/api/v1/public/password-resets*` + `PasswordResetMailer`; `ForgotPasswordView`/`ResetPasswordView`; `PasswordResetIT` |
| RF-15 | `SessionTerminator` (`FindByIndexNameSessionRepository`) em redefinição e troca de senha; `PasswordResetIT`, `ChangePasswordIT` |
| RF-16 | `PUT /api/v1/auth/active-company`; `SelectCompanyView`; `ActiveCompanyIT` |
| RF-17 | `AccessScope` + repositórios por `companyId` + RLS; `TenantIsolationIT`, `RlsIT` |
| RF-18 | `GET /api/v1/platform/companies`; `ActiveEmployeeCounter` (0 por enquanto); `PlatformCompanyListView`; `PlatformCompanyIT` |
| RF-19 | `PATCH .../subscription` com `If-Match` + `subscription_history`; `PlatformCompanyDetailView`; `SubscriptionAdminIT` |
| RF-20 | `POST .../admin-invitation/resend`; `PlatformCompanyIT` |
| RF-21 | `TrialLifecycleJob` + `trial_notifications` + `TrialMilestoneReached` → notification; `TrialLifecycleIT`, `TrialScheduleTest` |
| RF-22 | `TrialLifecycleJob` suspende e grava o histórico com autor sistema; `TrialLifecycleIT` |
| RF-23 | `SubscriptionWriteGuardFilter`; `SubscriptionWriteGuardIT` |
| RF-24 | `GET /api/v1/subscription`; `TrialBanner` |
| RF-25 | `PlatformAdminBootstrap` (startup, idempotente); `PlatformAdminBootstrapIT` |

## 13. Fora do escopo técnico

- MinIO, storage de arquivos e URLs pré-assinadas (PRD de atestados).
- Módulos `workforce`, `scheduling` e `absence`; implementação real do `ActiveEmployeeCounter` e do bloqueio por limite.
- Web Push, WhatsApp e templates HTML de e-mail.
- Pipeline de deploy (GitHub Actions), Caddy, Cloudflare e backup: entram numa entrega de infraestrutura antes do piloto em produção.
- Impersonação ("entrar como" uma empresa) pelo platform admin.
- 2FA, login por CPF, cache da membership (só se a medição mostrar necessidade).
- Offline do PWA além do shell (cache de leitura vem com a tela de escala).
