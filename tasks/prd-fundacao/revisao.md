# Revisão: Fundação

Data: 2026-12-21 · Escopo: `git diff main...HEAD` (branch `feat/fundacao`, 30 commits) · QA: aprovado no reteste

**Veredito: precisa de ajustes** (1 crítico, 6 importantes, 13 sugestões)

Revisão por área: backend (Java, Spring) e frontend + E2E, mais as migrations e o RLS. Cada item foi conferido no código.

## Crítico

| Arquivo:linha | Problema | Sugestão |
|---|---|---|
| `backend/.../identity/service/PasswordPolicy.java:20,30` (e `LoginRequestV1`, `NewPasswordRequestV1`, `AcceptInvitationRequestV1`) | O limite de 64 conta caracteres, mas o BCrypt aceita no máximo 72 **bytes** e lança `IllegalArgumentException` acima disso (no `encode` e no `matches`). Uma senha com acentos ou emoji passa pela política e passa de 72 bytes: dá 500 no aceite do convite, na redefinição e na troca de senha. No login também dá 500, e a tentativa não conta para o bloqueio. A techspec §7 supõe ASCII. | Validar `getBytes(UTF_8).length <= 72` no `PasswordPolicy` (tipo `weak-password`). No login, tratar acima de 72 bytes como credencial inválida antes do encoder. Teste com senha multibyte. |

## Importante

| Arquivo:linha | Problema | Sugestão |
|---|---|---|
| `identity/service/InvitationMailer.java:39`, `identity/service/PasswordResetMailer.java:37`, `billing/service/TrialMilestoneListener.java:44`, `application.yml` | A techspec §3 promete eventos "com registro e nova tentativa", mas nada reenvia uma publicação incompleta: não há `republish-outstanding-events-on-restart` nem `IncompleteEventPublications`. Se o SMTP falhar, o convite ou a redefinição nunca sai. Se a falha vier antes de gerar o token, o convite fica PENDING sem `tokenExpiresAt` e nunca expira. O aviso do teste grava por admin: reenviar duplicaria o aviso do primeiro admin. | Job que chama `resubmitIncompletePublicationsOlderThan(...)` (ou republicar ao reiniciar). Deixar o aviso do teste idempotente por admin. Teste de falha e reenvio. |
| `shared/error/GlobalExceptionHandler.java:34` com `billing/SubscriptionService.java:56-66` | Duas edições simultâneas passam pela checagem manual do `If-Match`. A segunda falha no `@Version` (`ObjectOptimisticLockingFailureException`) e vira 500, não o `412 stale-version` da techspec. O mesmo vale para o job das 06:00 contra uma edição, para dois aceites do mesmo convite (constraint única → `DataIntegrityViolationException`) e para `sort` com campo inexistente (`PropertyReferenceException`). | Mapear o lock otimista para 412, a violação de unicidade para 409 e o `PropertyReferenceException` para 400. Teste de concorrência da assinatura. |
| `frontend/src/components/AppShell.tsx:17` (e `App.tsx:16`) | O `ErrorBoundary` não tem `resetKeys`. Se uma tela quebra, o erro fica na tela mesmo depois de clicar em outro item do menu, até recarregar. | `resetKeys={[pathname]}` com `useLocation()`. Teste: tela que lança erro, navegar, a nova tela aparece. |
| `frontend/src/utils/formErrors.ts:13`, `frontend/src/utils/fieldErrors.ts:20` | Os erros do servidor presos a um campo (CNPJ já cadastrado, senha fraca) entram sem foco e sem live region, e nesses casos o `FormAlert` não aparece. Quem usa leitor de tela não ouve nada depois de enviar. O PRD §9 pede erros anunciados. | `setError(field, ..., { shouldFocus: true })` no primeiro erro. Teste: o foco vai para o CNPJ depois de um 409. |
| `e2e/playwright.config.ts:13,19` | Com `retries: 2` no CI e `trace: "on-first-retry"`, uma nova tentativa do `setup` grava no trace o `fill` e o corpo do POST de login, com a senha do platform admin em texto aberto, e isso vai para o relatório e para os artefatos do CI. | `use: { trace: "off" }` no projeto `setup`, ou login do setup pela API. |
| `identity/service/AuthService.java`, `identity/data/Invitation.java`, `identity/InvitationService.java`, `identity/service/InvitationTransactions.java`, `identity/data/User.java`, `shared/ratelimit/RateLimitFilter.java` | Passam de 100 linhas (135, 135, 128, 126, 125 e 103), e cerca de 25 linhas do `main` passam de 120 caracteres (ex.: `SubscriptionService.java:82`, `SubscriptionWriteGuardFilter.java:45`). Isso viola o `code-standards.md`. | Dividir o `AuthService` (login/bloqueio, sessão/escopo, troca de senha) e o `InvitationTransactions` (preview, accept). Quebrar as linhas longas. Pode ser um commit de limpeza. |

## Sugestão

| Arquivo:linha | Problema | Sugestão |
|---|---|---|
| `shared/ratelimit/RateLimitFilter.java:53`, `application.yml` | A chave é `getRemoteAddr()` sem `forward-headers-strategy`. Atrás do proxy, todos dividem um balde: 10 logins por minuto para o sistema inteiro. | `server.forward-headers-strategy` no perfil de produção, confiando só no proxy (techspec §8). Registrar no deploy. |
| `identity/web/SecurityConfig.java:44` | `/v3/api-docs/**` fica público também em produção. | Liberar só no perfil `dev` ou desligar o `springdoc.api-docs` em produção. |
| `notification/NotificationService.java:29-38` | A lista e o "marcar como lida" filtram só por `userId`, e a empresa fica só com o RLS. A techspec §8 pede as duas barreiras. | Consultar por `companyId` (do `AccessScope`) + `userId`. |
| `billing/service/TrialLifecycleJob.java:24` | O fuso está em texto no `@Scheduled`. | `zone = "${easyescala.zone}"`. |
| `frontend/src/components/RequireAuth.tsx:18` | O `from` guarda só o `pathname`, então os filtros da URL se perdem depois do login. | `pathname + search`. |
| `frontend/src/components/ViewErrorFallback.tsx:4` | Com falha no chunk de uma tela lazy (após um deploy), "Tentar de novo" nunca resolve. | Oferecer "Recarregar a página". |
| `frontend/src/components/NotificationBell.tsx:80` | O painel não fecha com Esc nem com clique fora, e o foco não volta ao sino. | Esc + devolver o foco, ou o Popover do base-ui. |
| `frontend/src/components/Tabs.tsx:16` | `role="tab"` sem setas nem roving tabindex. | `tabIndex` só na aba ativa + ←/→, ou botões com `aria-pressed`. |
| `frontend/src/hooks/useCompanyFilters.ts:24` | `?page=abc` vira `NaN` e cai no erro. Há linhas vazias sobrando nas linhas 5–7. | Usar 0 quando não for inteiro ≥ 0. |
| `e2e/tests/onboarding.spec.ts:45` | O `adminContext` não é fechado. | `await adminContext.close()`. |
| `frontend/src/services/apiClient.test.ts:86` | A linha passa de 120 caracteres. | Quebrar a linha. |
| Aceitar convite de conta nova já logado como outra pessoa (achado do reteste) | Não é falha de segurança: o token é a credencial, o POST exige CSRF, a senha é de quem aceita e o id da sessão muda. Num computador compartilhado, a pessoa sai da própria conta sem aviso. | No frontend, avisar "você vai sair da conta X" quando já houver sessão. **Decisão de produto: confirmar antes de fazer.** |
| `e2e/playwright.config.ts:7-8` | Há linhas vazias duplicadas. | Remover. |

## Conferido e sem problema
- **Isolamento por empresa:** o tenant vem sempre do `TenantContext`, e fora do escopo a resposta é 404 (`findByIdAndCompanyId`). O RLS tem `ENABLE` + `FORCE` em toda tabela com `company_id`, aplicado no checkout da conexão. O `runAsSystem` recusa rodar dentro de uma transação. O `ActiveMembershipFilter` relê o usuário e o membership a cada requisição. O `ModularityTest` garante as fronteiras dos módulos.
- **Tokens e login:** tokens de 32 bytes do `SecureRandom`, com só o SHA-256 no banco, de uso único. No login: hash falso para e-mail inexistente, bloqueio de 5 tentativas por 15 min, a mesma resposta 401 em todos os casos e troca do id da sessão. Os logs mascaram o e-mail e não registram senha, token nem cookie.
- **Frontend:** sem credenciais no storage, CSRF em todo método que não é GET, cache limpo no login, no logout e na troca de empresa, e fim de sessão leva ao login. Nada de tenant lido da URL, nenhuma regra trabalhista no cliente e nenhum `dangerouslySetInnerHTML`.
- **Regras da skill:** componentes com até 30 linhas, sem props spreading, telas lazy, só Tailwind, StrictMode ligado, campos com label e `aria-describedby`.
- **Testes:** cobrem isolamento, CSRF, bloqueio, rate limit, If-Match, somente leitura e o job do teste. No frontend, MSW, consultas por role e label, e os estados de carregando, vazio e erro. O E2E usa asserções web-first, sem espera fixa.

## Correções (2026-12-21, tarefas 21 a 24)

| Item | Situação | Commit |
|---|---|---|
| Crítico: senha acima de 72 bytes | Corrigido (tarefa 21) | `d6f3460` |
| Importante: lock otimista, unicidade e sort viram 500 | Corrigido (tarefa 21) | `d6f3460` |
| Importante: eventos sem reenvio | Corrigido (tarefa 22) | `7d3db15` |
| Importante: tela com erro não destrava | Corrigido (tarefa 23) | `0dcc25a` |
| Importante: erro de campo sem anúncio | Corrigido (tarefa 23) | `0dcc25a` |
| Importante: trace do setup com a senha | Corrigido (tarefa 23) | `0dcc25a` |
| Importante: tamanho de classes e linhas | Corrigido. As entidades JPA `Invitation` (123) e `User` (117) ficam como exceção aceita pelo usuário em 2026-12-21: só campos e getters em uso, com `@Column` explícito como no resto do projeto | `b8ae7d9` |
| Sugestão: fuso do `TrialLifecycleJob` | Corrigido (tarefa 24) | `b8ae7d9` |

As outras sugestões continuam abertas. Verificações depois das correções: `./mvnw verify` (188 testes, 96,8% de linhas); frontend com lint, typecheck, 245 testes (97,1%) e build; E2E 3/3.

**Veredito após as correções: pronto para PR.**
