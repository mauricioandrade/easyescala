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

- [ ] CnpjValidatorTest: CNPJs numéricos válidos e inválidos, alfanumérico válido (exemplo oficial da RFB), máscara, tamanho errado
- [ ] TokenGeneratorTest: 43 caracteres Base64URL, hash determinístico de 64 hex, dois tokens diferentes
- [ ] GlobalExceptionHandlerTest (WebMvc slice): 400 com campos, 404, BusinessException com type e status
- [ ] TenantAwareDataSourceIT: a conexão recebe `app.company_id` do contexto; sem contexto fica vazio e `bypass_rls = off`
- [ ] AuditLogIT: grava o evento; o usuário do app não consegue UPDATE/DELETE

## Critérios de pronto

- [ ] Ninguém fora do `shared` precisa mexer no handler global para criar um erro novo
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

Isto é a base da segunda barreira (RF-17): falha fechada quando não há contexto. Mantenha as classes abaixo de 100 linhas.
