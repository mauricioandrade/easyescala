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

- [ ] Suíte existente passa sem mudança de comportamento

## Critérios de pronto

- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

—
