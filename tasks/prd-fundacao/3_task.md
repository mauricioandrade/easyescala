# Tarefa 3: Módulo shared: tenant, RLS na conexão, erros, tempo, CNPJ, tokens e auditoria

| Campo | Valor |
|---|---|
| Depende de | 1 |
| Paralelizável | não |
| Requisitos | RF-01 (CNPJ), RF-17 |
| Techspec | seções 3 (ligação do tenant), 4 (audit_events), 7, 8 |

## Objetivo

O `shared` oferece `TenantContext`/`AccessScope`, o `TenantAwareDataSource` que leva o tenant para o PostgreSQL, o handler global de Problem Details, o `Clock`, o `CnpjValidator`, o `TokenGenerator` e o `AuditLog`.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/shared/tenant/ (TenantContext, AccessScope, Role, TenantAwareDataSource, DataSourceConfig)
  - backend/src/main/java/br/com/easyescala/shared/error/ (BusinessException, NotFoundException, GlobalExceptionHandler)
  - backend/src/main/java/br/com/easyescala/shared/time/ClockConfig.java
  - backend/src/main/java/br/com/easyescala/shared/cnpj/ (CnpjValidator, @ValidCnpj)
  - backend/src/main/java/br/com/easyescala/shared/security/TokenGenerator.java (32 bytes, Base64URL, SHA-256 hex)
  - backend/src/main/java/br/com/easyescala/shared/audit/ (AuditLog, AuditEvent entity/repo)
  - backend/src/main/resources/db/migration/V2__create_audit_events.sql
  - testes em backend/src/test/java/br/com/easyescala/shared/...
- **Alterar:** —
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. `TenantContext` (ThreadLocal/ScopedValue) com `companyId`, `userId`, `role`, `bypass`; `runAsSystem(Supplier)` e `clear()`.
2. `TenantAwareDataSource` (delegate do Hikari) executa `set_config(app.company_id)` e `set_config(app.bypass_rls)` em cada `getConnection()`.
3. `BusinessException(type, status, message)` com o `type` em URI (`https://easyescala.com.br/problems/{type}`); o handler converte isso, Bean Validation (400 com `errors[]`) e `NotFoundException` (404) em `ProblemDetail`. Mensagens para o usuário em português.
4. `CnpjValidator`: numérico e alfanumérico (techspec §4), normaliza (sem máscara, maiúsculas).
5. `AuditLog.record(type, targetId, payload)` grava em `audit_events` (sem UPDATE/DELETE para o app: `REVOKE` na migration). RLS na tabela, conforme a techspec.

## Testes

- [x] CnpjValidatorTest: CNPJs numéricos válidos e inválidos, alfanumérico válido (exemplo oficial da RFB), máscara, tamanho errado
- [x] TokenGeneratorTest: 43 caracteres Base64URL, hash determinístico de 64 hex, dois tokens diferentes
- [x] GlobalExceptionHandlerTest (WebMvc slice): 400 com campos, 404, BusinessException com type e status
- [x] TenantAwareDataSourceIT: a conexão recebe `app.company_id` do contexto; sem contexto fica vazio e `bypass_rls = off`
- [x] AuditLogIT: grava o evento; o usuário do app não consegue UPDATE/DELETE

## Critérios de pronto

- [x] Ninguém fora do `shared` precisa mexer no handler global para criar um erro novo
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Isto é a base da segunda barreira (RF-17): falha fechada quando não há contexto. Mantenha as classes abaixo de 100 linhas.

**Feito (2026-12-21), notas para as próximas tarefas:**
- `shared` é um módulo **OPEN** no Spring Modulith (`package-info.java`): os outros módulos podem usar os subpacotes dele (`tenant`, `error`, `cnpj`, `security`, `audit`, `config`).
- `TenantContext.runAsSystem(...)` **recusa rodar dentro de uma transação** (lança `IllegalStateException`): a conexão já teria sido configurada. Chame-o por fora do `@Transactional` (no controller, no filtro, no job, no ouvinte), nunca dentro do service transacional.
- `TenantAwareDataSource` embrulha só o bean `dataSource` (o Flyway usa o próprio DataSource com o usuário owner).
- Erros: lance `new BusinessException(HttpStatus.X, "tipo-em-kebab", "Mensagem em português.")` ou `NotFoundException`; o handler global já converte em Problem Details (`type` = `https://easyescala.com.br/problems/{tipo}`). Validação → 400 com `errors[{field,message}]`.
- `AuditLog.record(AuditEntry.of(tipo, alvo, payload))` usa a empresa e o ator do contexto; em modo sistema use `.forCompany(id)`. A tabela é append-only para o app.
- `AppProperties` (`easyescala.zone`, `frontend-url`, `mail.from`) e o bean `Clock` no fuso de São Paulo estão disponíveis.
- CNPJ: `CnpjValidator.normalize/isValid` e a anotação `@ValidCnpj` (numérico e alfanumérico, conferido com o exemplo oficial `12.ABC.345/01DE-35`).
- Cobertura do backend: 95,4% das linhas.
