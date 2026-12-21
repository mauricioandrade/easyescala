# Tarefa 8: Convites do admin da empresa e envio por e-mail

| Campo | Valor |
|---|---|
| Depende de | 5, 7 |
| Paralelizável | sim (com 10 e 12) |
| Requisitos | RF-03, RF-07, RF-17 |
| Techspec | seções 3 (eventos), 5 (admin), 8 |

## Objetivo

O admin da empresa lista, cria, reenvia e cancela convites de outros admins; cada convite sai por e-mail depois do commit, com token de uso único guardado só como hash.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/identity/InvitationService.java (API pública: `invite(companyId, name, email, role)` usada também pelo platform)
  - backend/src/main/java/br/com/easyescala/identity/service/InvitationMailer.java (ouvinte de InvitationIssued)
  - backend/src/main/java/br/com/easyescala/identity/InvitationIssued.java
  - backend/src/main/java/br/com/easyescala/identity/web/v1/ (InvitationControllerV1, CreateInvitationRequestV1, InvitationV1)
  - backend/src/test/java/br/com/easyescala/identity/ (InvitationAdminIT, InvitationMailerIT, InvitationIsolationIT)
- **Alterar:** —
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. Regras: só `COMPANY_ADMIN` nesta entrega (`422 role-not-allowed`); `409 invitation-pending` e `409 already-member`; reenviar e cancelar só `PENDING` (`422 invitation-not-pending`).
2. Criar e reenviar publicam `InvitationIssued(invitationId)`; o `InvitationMailer` (`@ApplicationModuleListener`, modo sistema) gera o token, grava o hash e a validade (72 h), e envia o link `{frontendUrl}/convite/{token}` com o nome da empresa (`CompanyDirectory`).
3. Convite com `token_expires_at` vencido é exibido como `EXPIRED` (calculado na consulta ou atualizado na leitura).
4. Auditoria: criado, reenviado, cancelado.

## Testes

- [ ] InvitationAdminIT: cria (201), lista paginada, reenvia (token antigo deixa de valer), cancela (REVOKED), erros 409/422
- [ ] InvitationMailerIT: o e-mail capturado tem o link; o banco tem só o hash; nova tentativa troca o token
- [ ] InvitationIsolationIT: admin da empresa A não lista, reenvia nem cancela convite da B (404)

## Critérios de pronto

- [ ] RF-03 e RF-07 atendidos
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

O token nunca vai no evento (techspec §3). Use `Clock` para a validade.
