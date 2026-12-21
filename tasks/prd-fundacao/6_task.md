# Tarefa 6: Módulo identity: dados, política de senha e bootstrap do platform admin

| Campo | Valor |
|---|---|
| Depende de | 3, 4 |
| Paralelizável | sim (com 5) |
| Requisitos | RF-11, RF-25 |
| Techspec | seções 4 (V5), 7, 8 |

## Objetivo

Existem as tabelas e entidades de identidade (usuário, membership, convite, token de redefinição, aceite de termos, sessão e registro de eventos), a `PasswordPolicy` e o platform admin criado no startup.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V5__create_identity_session_events.sql
  - backend/src/main/java/br/com/easyescala/identity/data/ (User, Membership, Invitation, PasswordResetToken, TermsAcceptance + repositórios)
  - backend/src/main/java/br/com/easyescala/identity/service/PasswordPolicy.java + backend/src/main/resources/security/common-passwords.txt
  - backend/src/main/java/br/com/easyescala/identity/service/PlatformAdminBootstrap.java
  - backend/src/test/java/br/com/easyescala/identity/ (PasswordPolicyTest, PlatformAdminBootstrapIT)
- **Alterar:**
  - .env.example (EASYESCALA_BOOTSTRAP_ADMIN_EMAIL / _PASSWORD)
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. V5: tabelas da techspec §4 (identidade), schema oficial do Spring Session JDBC para PostgreSQL e o `event_publication` do Spring Modulith; RLS em `memberships` e `invitations`.
2. `PasswordPolicy.validate(password)`: 10 a 64 caracteres, fora da lista comum (sem diferenciar maiúsculas), lançando `BusinessException(422 weak-password)` com o motivo.
3. Baixar a lista de 10 mil senhas comuns do SecLists (MIT) e conferir o conteúdo antes de versionar.
4. `PasswordEncoder` (`DelegatingPasswordEncoder`, BCrypt).
5. `PlatformAdminBootstrap` (`ApplicationRunner`, modo sistema): se as variáveis existirem e não houver platform admin, cria um, aplicando a política de senha.

## Testes

- [x] PasswordPolicyTest: 9 caracteres recusado; 10 aceito; 65 recusado; senha comum ("password123") recusada mesmo com maiúsculas
- [x] PlatformAdminBootstrapIT: cria na primeira subida; não duplica na segunda; sem variáveis não faz nada; senha fraca falha a subida com mensagem clara

## Critérios de pronto

- [x] RF-25 atendido (sem tela pública de cadastro)
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Depende da 4 porque `memberships`, `invitations` e os outros têm FK para `companies` (V3). Mapeie os enums como `varchar` com `@Enumerated(STRING)`. E-mail sempre comparado em minúsculas.

**Feito (2026-12-21), notas para as próximas tarefas:**
- Lista de senhas: as 10 mil mais comuns **com 10 a 64 caracteres** (filtradas da `xato-net-10-million-passwords-1000000` do SecLists, MIT). A "10k-most-common" tinha só 51 senhas com 10+ caracteres e nem incluía "password123". Techspec atualizada.
- Hashes de token e UF usam `varchar(n)`, não `char(n)`: o `ddl validate` do Hibernate não aceita `char` mapeado como `String`.
- V5 também adiciona a FK `notifications.user_id → users`. Os testes que criam avisos precisam de um usuário real: use `UserFixture.createMember(userRepository)`.
- `audit_events.company_id` continua **sem FK** de propósito (log append-only; os testes de auditoria usam empresas fictícias).
- O cleanup do Spring Session foi religado (removido `cleanup-cron: "-"`).
- `PLATFORM_ADMIN` é `users.platform_admin`; `Membership` recusa esse papel. E-mail sempre normalizado com `User.normalizeEmail` (strip + minúsculas), e a busca é `findByEmail(normalizado)`.
- Bootstrap: `easyescala.bootstrap.admin-email/admin-password/admin-name` (variáveis `EASYESCALA_BOOTSTRAP_ADMIN_*`). Senha fraca derruba a subida com `IllegalStateException` citando a variável. `PasswordPolicy` lança `BusinessException(422, weak-password)`.
- **Para você rodar no banco local:** a V5 é nova (crie também as variáveis `EASYESCALA_BOOTSTRAP_ADMIN_*` no `.env`).
