# Tarefa 24: Revisão: classes e linhas dentro do tamanho das regras

| Campo | Valor |
|---|---|
| Depende de | 21, 22 |
| Paralelizável | não |
| Requisitos | `revisao.md`: importante 6 |
| Techspec | — |

## Objetivo

Classes do backend com até 100 linhas e linhas com até 120 caracteres, sem mudar comportamento.

## Arquivos

- **Alterar:**
  - backend/.../identity/service/AuthService.java, InvitationTransactions.java, InvitationService.java
  - backend/.../identity/data/Invitation.java, User.java
  - backend/.../shared/ratelimit/RateLimitFilter.java
  - arquivos com linhas acima de 120 caracteres
- **Não tocar:** migrations já existentes, `.env`

## Passos

1. Dividir `AuthService` (login e bloqueio / sessão e escopo / troca de senha) e `InvitationTransactions` (preview / accept).
2. Enxugar as entidades e o filtro.
3. Quebrar as linhas longas.

## Testes

- [x] Suíte existente passa sem mudança de comportamento

## Critérios de pronto

- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas (exceto as duas entidades, ver Notas)
- [x] Commit na branch `feat/fundacao`

## Notas

- `AuthService` (139 → 88): saíram `PasswordChecker` (comparação de senha com o limite de 72 bytes e o hash falso), `PasswordChangeService` (troca de senha; o `AuthControllerV1` passou a usá-lo) e `RequestIdentityResolver` (identidade por requisição; usado pelo `ActiveMembershipFilter`).
- `InvitationTransactions` (126 → 90): `InvitationLookup` ficou com a prévia e a busca do convite pelo token (com o `ExpiredInvitationException`).
- `InvitationService` (128 → 90): `InvitationGuard` ficou com as checagens de papel, de membro existente, de convite pendente e de "ainda pendente" para reenviar/revogar.
- `SubscriptionService` (128 → 97): `billing.service.SubscriptionChanges` aplica a mudança e monta o diff do histórico.
- `RateLimitFilter` (103 → 82): `TrackedBucket` em arquivo próprio.
- `TrialLifecycleJob`: fuso vem de `${easyescala.zone}` (sugestão da revisão) e o laço virou `processSafely`.
- Todas as linhas do `main` com até 120 caracteres.
- **Ficam acima de 100 linhas:** as entidades JPA `Invitation` (123) e `User` (117). Tirei os getters sem uso; o resto são campos com `@Column` e getters usados. Dividir exigiria `@Embeddable` (com o problema de o Hibernate devolver `null` quando todas as colunas são nulas) ou tirar os `@Column(name=...)`, que é o padrão das outras entidades. Decisão pendente com o usuário.
- Verificação: `./mvnw verify` com 188 testes (incluindo o `ModularityTest`) passando e 96,8% de linhas. O backend rodando localmente precisa ser reiniciado para pegar as mudanças das tarefas 21, 22 e 24.
