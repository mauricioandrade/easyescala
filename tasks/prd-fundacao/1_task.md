# Tarefa 1: Esqueleto do backend e infraestrutura local

| Campo | Valor |
|---|---|
| Depende de | — |
| Paralelizável | sim |
| Requisitos | RNF (base para todos) |
| Techspec | seções 3, 4 (papéis do banco), 10 |

## Objetivo

Existe um projeto Spring Boot 4.2.1 / Java 25 em `backend/` que sobe contra o PostgreSQL do `docker-compose.yml`, com Flyway, virtual threads, Actuator, springdoc e o teste de modularidade passando.

## Arquivos

- **Criar:**
  - backend/ (gerado pelo start.spring.io: pom.xml, mvnw, .mvn/, EasyEscalaApplication.java)
  - docker-compose.yml (postgres:18 + axllent/mailpit)
  - infra/postgres/init/01-roles.sql (papéis easyescala_owner e easyescala_app)
  - .env.example
  - backend/src/main/resources/application.yml, backend/src/main/resources/application-test.yml
  - backend/src/main/resources/db/migration/V1__grants_and_helpers.sql
  - backend/src/test/java/br/com/easyescala/ModularityTest.java
  - backend/src/test/java/br/com/easyescala/support/PostgresTestContainer.java (base dos ITs, conectando como easyescala_app)
- **Alterar:**
  - AGENTS.md (só se algum comando mudar)
  - .agents/rules/folder-structure.md (módulos `notification` e `platform`, techspec §3)
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. Gerar o projeto no start.spring.io (Maven, Java 25, Boot 4.2.1, pacote `br.com.easyescala`, artefato `easyescala`) com as dependências da techspec §10 (backend). Bucket4j e springdoc entram fixos no `pom.xml`. JaCoCo com `check` de 80% de linhas no `verify`.
2. `docker-compose.yml`: postgres na 5432 (volume nomeado, script de init montado) e mailpit nas portas 1025/8025. Variáveis vindas do `.env` (com `.env.example` versionado).
3. Script de init: cria `easyescala_owner` (dono do banco) e `easyescala_app` (LOGIN, sem BYPASSRLS).
4. `application.yml`: datasource com `easyescala_app`, `spring.flyway.user/password` com `easyescala_owner`, `spring.threads.virtual.enabled`, shutdown gracioso, `spring.jpa.open-in-view=false`, `ddl-auto=validate`, fuso `America/Sao_Paulo`, mail apontando para o Mailpit, tudo por `${VAR}`.
5. `V1`: `GRANT USAGE` no schema, `ALTER DEFAULT PRIVILEGES` (SELECT/INSERT/UPDATE/DELETE em tabelas e USAGE em sequences) para `easyescala_app`.
6. Base de IT com Testcontainers (postgres:18, mesmo script de init, app como `easyescala_app`, Flyway como owner), reutilizável por todos os `*IT`.
7. `ModularityTest` com `ApplicationModules.of(EasyEscalaApplication.class).verify()`; atualizar o `folder-structure.md` com os módulos `notification` e `platform`.

## Testes

- [x] ModularityTest passa
- [x] `ApplicationStartupIT`: o contexto sobe com Testcontainers, o Flyway aplica V1 e `/actuator/health` responde 200

## Critérios de pronto

- [x] `docker compose up -d` sobe Postgres e Mailpit
- [x] `./mvnw verify` passa (contexto + modularidade)
- [x] Nenhum segredo no repositório; `.env` ignorado
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Não rode o backend contra o banco local para aplicar migrations (AGENTS.md): os ITs usam Testcontainers. Confira a documentação do Boot 4.2 para o nome dos starters (ex.: Flyway virou `spring-boot-starter-flyway`?) antes de fixar o `pom.xml`. O Docker Compose support do Boot não entra (decisão: sem dependência extra).

**Feito (2026-12-21):** o Boot 4.2.1 já traz `spring-boot-starter-flyway`. O registro de eventos usa `spring-modulith-starter-jdbc` (o `-jpa` gerado pelo start.spring.io exigiria a tabela já no `ddl-auto=validate`). O cleanup do Spring Session está desligado (`cleanup-cron: "-"`) até a V5 criar as tabelas: **religar na tarefa 6**. O health do e-mail está desligado (SMTP fora do ar não derruba o app). O usuário do app não lê `flyway_schema_history` (esperado). O backend lê o `.env` nativamente via `spring.config.import`. As funções SQL `current_company_id()` e `rls_bypassed()` (V1) servem para as políticas RLS.
