# Tarefa 10: Esqueci a senha

| Campo | Valor |
|---|---|
| Depende de | 5, 7 |
| Paralelizável | sim (com 8 e 12) |
| Requisitos | RF-14, RF-15 |
| Techspec | seções 3 (eventos), 5 (públicas), 8 |

## Objetivo

Qualquer pessoa pede a redefinição com resposta neutra; quem tem conta recebe um link de uso único válido por 1 h; a senha nova encerra todas as sessões.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/identity/web/v1/ (PasswordResetControllerV1, PasswordResetRequestV1, NewPasswordRequestV1)
  - backend/src/main/java/br/com/easyescala/identity/service/PasswordResetService.java
  - backend/src/main/java/br/com/easyescala/identity/service/PasswordResetMailer.java + PasswordResetRequested.java
  - backend/src/test/java/br/com/easyescala/identity/PasswordResetIT.java
- **Alterar:** —
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. `POST /public/password-resets` → 202 sempre; publica `PasswordResetRequested` só se o usuário existir e estiver ativo.
2. O mailer gera o token (hash, 1 h) e envia o link `{frontendUrl}/redefinir-senha/{token}`; um pedido novo invalida os anteriores.
3. `GET` valida (204/404); `POST` aplica a `PasswordPolicy`, troca a senha, marca `used_at`, zera o bloqueio e encerra todas as sessões (`SessionTerminator`).

## Testes

- [x] PasswordResetIT: e-mail existente e inexistente → mesma resposta, só o existente recebe e-mail; link usado ou com mais de 1 h (Clock) → 404; redefinição encerra a sessão aberta em outro "navegador"; senha fraca → 422

## Critérios de pronto

- [x] RF-14 e RF-15 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Usuário desativado não recebe link.

**Feito (2026-12-21):** mesmo padrão dos convites (evento `PasswordResetRequested(userId)` → `@Async @TransactionalEventListener` → token gerado no ouvinte, só o hash no banco, validade de 1 h). Um pedido novo marca os tokens abertos como usados. Usuário desativado ou inexistente não gera evento (a resposta é sempre 202 com corpo vazio). A redefinição zera o bloqueio de login e encerra **todas** as sessões. `users` e `password_reset_tokens` não têm RLS, então aqui não é preciso usar o modo sistema.
