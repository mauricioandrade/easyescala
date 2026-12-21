# Tarefa 5: Módulo notification: envio de e-mail e avisos no app

| Campo | Valor |
|---|---|
| Depende de | 3 |
| Paralelizável | sim (com 4 e 6) |
| Requisitos | RF-03, RF-14, RF-21 (meio de envio) |
| Techspec | seções 3 (eventos), 4 (V4), 7 |

## Objetivo

O `notification` envia e-mail em texto pela porta `EmailSender` (SMTP/Mailpit) e grava avisos no app pelo `NotificationService`, sem endpoints ainda.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V4__create_notifications.sql
  - backend/src/main/java/br/com/easyescala/notification/EmailSender.java, EmailMessage.java, NotificationService.java
  - backend/src/main/java/br/com/easyescala/notification/service/SmtpEmailSender.java
  - backend/src/main/java/br/com/easyescala/notification/data/ (Notification, NotificationRepository)
  - backend/src/test/java/br/com/easyescala/support/CapturingEmailSender.java + backend/src/test/java/br/com/easyescala/notification/NotificationServiceIT.java
- **Alterar:** —
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. V4 com `notifications` e RLS.
2. `EmailSender.send(EmailMessage(to, subject, body))`; `SmtpEmailSender` com `JavaMailSender`, remetente por config, sem logar o e-mail completo.
3. `NotificationService.notify(companyId, userId, type, title, body)`, `listFor(userId, unreadOnly, pageable)` e `markRead(id, userId)` (filtrando pela empresa do contexto).
4. `CapturingEmailSender` (bean `@Primary` no perfil de teste) para os ITs dos próximos módulos.

## Testes

- [x] NotificationServiceIT: cria, lista não lidos, marca como lido; aviso de outra empresa não aparece
- [x] SmtpEmailSenderTest: monta a mensagem (para, assunto, corpo, remetente)

## Critérios de pronto

- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Os endpoints de avisos entram na tarefa 13. HTML fica fora (techspec §13).

**Feito (2026-12-21):** API pública do módulo: `EmailSender`/`EmailMessage` e `NotificationService` (`notify(NewNotification)`, `listFor(userId, unreadOnly, pageable)`, `markRead(id, userId)` → `NotFoundException` para aviso de outro usuário). `notifications.user_id` ainda **sem FK**: adicionar `REFERENCES users (id)` na V5 (tarefa 6). `EmailMasker` (shared/privacy) mascara e-mails nos logs. Testes de integração: `IntegrationTest` importa `TestMailConfig`, então o `EmailSender` é o `CapturingEmailSender` (use `capturingEmailSender.lastTo(email)` para ler o e-mail enviado).
