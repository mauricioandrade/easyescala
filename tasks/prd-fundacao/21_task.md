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

- [x] Senha de 40 caracteres acentuados (> 72 bytes) é recusada com 422 `weak-password`
- [x] Login com senha > 72 bytes responde 401 `invalid-credentials`
- [x] Lock otimista vira 412, violação de unicidade vira 409, sort inválido vira 400

## Critérios de pronto

- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

- `PasswordPolicy.fitsHash` mede a senha em bytes UTF-8 (limite de 72 do BCrypt). O `AuthService` só chama o encoder quando a senha cabe: no login e na troca de senha, uma senha maior conta como errada (e para o bloqueio).
- `GlobalExceptionHandler`: lock otimista → 412 `stale-version`; unicidade (SQLState 23505) → 409 `conflict`; outras violações de integridade seguem como erro inesperado (500, com log); `PropertyReferenceException` (Spring Data 4: `org.springframework.data.core`) → 400 `invalid-sort`.
- Verificação: `./mvnw verify` com 186 testes passando e 96,4% de linhas.
