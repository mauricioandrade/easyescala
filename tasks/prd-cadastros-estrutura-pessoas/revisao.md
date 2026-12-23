# Revisão: Cadastros de estrutura e pessoas

Data: 2026-12-22 · Diff: `git diff main...HEAD` (branch `feat/cadastros-estrutura-pessoas`, até 2c1329e)

Áreas revisadas:
- **Backend:** segurança (`SecurityConfig`, `RequestIdentityResolver`, `AccessScope`), workforce (serviços, busca nativa, limite do plano, job de acesso, convites), company (arquivamento) e identity (acesso e convites de funcionário).
- **Frontend:** hooks de dados e mutação, services e cache.
- **Padrões:** tamanho de arquivos e linhas, comentários, logs.

O que está bom:
- **Busca:** a busca nativa usa só parâmetros ligados (`EmployeeSearchRepository`), escapa o `LIKE` e ordena por uma lista fechada de campos. Não há risco de SQL injection.
- **Escopo:** é resolvido num único lugar (`EmployeeTimelines.requireReadable/requireWritable`). Fora do escopo a resposta é 404, inclusive para quem recebe uma transferência futura e só pode ler.
- **Limite do plano:** é serializado por um lock na linha da assinatura (`EmployeeLimitLock`, `Propagation.MANDATORY`). Há teste de concorrência.
- **Logs:** nenhum registra CPF, token ou senha. O único log novo registra só o `employeeId`.

## Crítico

Nenhum.

## Importante

| Arquivo:linha | Problema | Sugestão |
|---|---|---|
| `backend/.../identity/web/SecurityConfig.java:44` | Quem chama uma rota fora do próprio papel recebe **403** do `accessDeniedHandler`. A `api.md` §7 ("fora do escopo → 404, nunca 403") e o PRD (RF-27, RF-30) pedem "não encontrado". É o bug 1 do QA. | Responder 404 `not-found` em toda negação de papel. Manter 403 só para falha de CSRF (`CsrfException`). Atualizar os ITs que esperam 403 e a linha de isolamento da techspec. |
| `backend/.../identity/web/v1/MemberV1.java` | O record aninhado `MemberV1.DepartmentV1` tem o mesmo nome simples de `company/web/v1/DepartmentV1`. O springdoc gera um só schema `DepartmentV1`, e o `types/api.ts` sai errado para uma das duas rotas. | Renomear o aninhado para `MemberDepartmentV1` e regenerar `types/api.ts`. |
| `frontend/src/hooks/useMembers.ts`, `useInvitations.ts`, `useEmployees.ts`, `useSubscription.ts` | Com o `staleTime` global de 30 s, uma lista que outra pessoa mudou (gestor aceitou o convite, funcionário cadastrado por outro gestor, contador do plano) continua velha ao reabrir a tela. Visto no QA: "Nenhum gestor ainda" depois do aceite. | Usar `staleTime: 0` nessas consultas: ao montar a tela, o cache aparece e é atualizado em segundo plano. As mutações da própria tela continuam invalidando o cache. |

## Sugestão

| Arquivo:linha | Problema | Sugestão |
|---|---|---|
| `backend/src/test/.../company/DepartmentDirectoryIT.java` (112 linhas), `identity/invitation/ManagerInvitationIT.java` (101), `company/CompanyServiceIT.java` (95 → 106) | Passam do limite de 100 linhas por arquivo (`code-standards.md`). | Separar em dois ITs por assunto. |
| `backend/src/test/.../billing/SubscriptionWriteGuardIT.java`, `InvitationIsolationIT.java`, `ManagerAccessIT.java`, `MemberDeactivationIT.java`; `frontend/src/utils/navItems.test.ts` | Linhas com mais de 120 caracteres. | Quebrar a linha. |
| `V9__create_workforce.sql:…` | Linha com mais de 120 caracteres. | Não mexer: a migration já foi aplicada. |
| Login de funcionário desligado | O login continua aceito; a sessão entra sem empresa ativa (QA, observação). Está coerente com "a pessoa pode ter outras empresas". | Decisão de produto, sem mudança de código. Registrar no PRD se for a regra. |

## Veredito

**Precisa de ajustes**: os 3 itens importantes. Nenhum item crítico.

## Correções aplicadas (2026-12-22)

| Item | O que mudou |
|---|---|
| 403 → 404 | `HidingAccessDeniedHandler`: toda negação de papel responde 404 `not-found`, e a falha de CSRF segue em 403. O 403 de assinatura suspensa (`SubscriptionWriteGuardFilter`) não muda. ITs atualizados e renomeados (`shouldHide…`). A techspec desta funcionalidade e a da Fundação (§ isolamento, `/platform/**`) foram ajustadas conforme a visão §57. |
| `DepartmentV1` no OpenAPI | O aninhado virou `MemberV1.MemberDepartmentV1`. Falta regenerar `frontend/src/types/api.ts` com o backend reiniciado (`npm run generate:api`). |
| Cache de 30 s | `SHARED_DATA_STALE_TIME_MS = 0` nas consultas de gestores e admins, convites, funcionários (lista e detalhe) e assinatura. Novo teste: `hooks/sharedData.test.tsx` falha com 30 s e passa com 0. |
| ITs > 100 linhas | Saíram `CompanyDirectoryIT` (de `CompanyServiceIT`) e `DepartmentDirectoryIsolationIT` (de `DepartmentDirectoryIT`). `ManagerInvitationIT` ficou com 101 linhas: dividir só por 1 linha não compensa. |
| Linhas > 120 | Quebradas nos 4 ITs citados e no `navItems.test.ts`. |
| Login sem vínculo ativo | Decisão do usuário: o funcionário desligado perde o acesso, e o login é recusado. `AuthService.login` responde 401 `access-ended` ("Seu acesso ao EasyEscala foi encerrado. Fale com a sua empresa.") a quem não tem nenhum vínculo ativo, exceto o platform admin. Vale também para admin e gestor desativados, e o login só é checado depois da senha correta. A tela de login mostra a mensagem. Os ITs usam o fixture novo `activeMember`. |
| `types/api.ts` | Regenerado com o backend novo: `MemberDepartmentV1` separado de `DepartmentV1`. |

Verificações depois das correções: `./mvnw verify` passou; no frontend, `npm run lint`, `npm run typecheck` e `vitest` passaram (65 arquivos, 336 testes).
