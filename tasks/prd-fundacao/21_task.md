# Tarefa 21: Revisão: senha em bytes e erros de concorrência viram 4xx

| Campo | Valor |
|---|---|
| Depende de | 20 |
| Paralelizável | não |
| Requisitos | RF-02, RF-04, RF-06, RF-14 (`revisao.md`: crítico e importante 2) |
| Techspec | seções 3, 7 e 8 |

## Objetivo

Senhas acima de 72 bytes (UTF-8) são recusadas como senha fraca, sem 500. Disputas de concorrência e ordenação inválida respondem 412, 409 ou 400 em vez de 500.

## Arquivos

- **Alterar:**
  - backend/.../identity/service/PasswordPolicy.java
  - backend/.../identity/service/AuthService.java (login)
  - backend/.../shared/error/GlobalExceptionHandler.java
  - testes correspondentes
- **Não tocar:** migrations já existentes, `.env`

## Passos

1. `PasswordPolicy`: recusar senha com mais de 72 bytes em UTF-8 (`weak-password`).
2. Login: senha acima de 72 bytes é credencial inválida (conta para o bloqueio), sem chamar o encoder.
3. `GlobalExceptionHandler`: `OptimisticLockingFailureException` → 412 `stale-version`; `DataIntegrityViolationException` → 409 `conflict`; `PropertyReferenceException` → 400 `invalid-sort`.

## Testes

- [ ] Senha de 40 caracteres acentuados (> 72 bytes) é recusada com 400 `weak-password`
- [ ] Login com senha > 72 bytes responde 401 `invalid-credentials`
- [ ] Lock otimista vira 412, violação de unicidade vira 409, sort inválido vira 400

## Critérios de pronto

- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

—
