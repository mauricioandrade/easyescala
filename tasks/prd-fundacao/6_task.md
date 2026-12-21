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

- [ ] PasswordPolicyTest: 9 caracteres recusado; 10 aceito; 65 recusado; senha comum ("password123") recusada mesmo com maiúsculas
- [ ] PlatformAdminBootstrapIT: cria na primeira subida; não duplica na segunda; sem variáveis não faz nada; senha fraca falha a subida com mensagem clara

## Critérios de pronto

- [ ] RF-25 atendido (sem tela pública de cadastro)
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

Depende da 4 porque `memberships`, `invitations` e os outros têm FK para `companies` (V3). Mapeie os enums como `varchar` com `@Enumerated(STRING)`. E-mail sempre comparado em minúsculas.
