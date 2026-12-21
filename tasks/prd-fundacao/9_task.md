# Tarefa 9: Aceite público do convite e termos de uso

| Campo | Valor |
|---|---|
| Depende de | 8 |
| Paralelizável | sim (com 11 e 13) |
| Requisitos | RF-04, RF-05, RF-06 |
| Techspec | seções 5 (públicas), 7 (termos), 8 |

## Objetivo

A pessoa convidada vê a empresa e o próprio nome pelo link, cria a senha (ou entra com a conta existente), aceita os termos com versão e já fica logada.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/identity/web/v1/ (PublicInvitationControllerV1, InvitationPreviewV1, AcceptInvitationRequestV1)
  - backend/src/main/java/br/com/easyescala/identity/service/InvitationAcceptanceService.java
  - backend/src/main/java/br/com/easyescala/identity/service/LegalProperties.java (versões dos termos)
  - backend/src/test/java/br/com/easyescala/identity/ (InvitationFlowIT, InvitationExistingAccountIT)
- **Alterar:**
  - backend/src/main/resources/application.yml (`easyescala.legal.*`)
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. `GET /public/invitations/{token}`: busca pelo hash em modo sistema; 404 inválido/usado/cancelado; 410 expirado (e marca `EXPIRED`).
2. `POST .../accept`: conta nova exige senha válida; conta existente exige sessão com o mesmo e-mail (401 se não); `acceptTerms` + versões atuais (422 se faltar ou estiver desatualizada); cria `users` (se novo), `memberships`, `terms_acceptances`, marca `ACCEPTED`, zera o token, abre a sessão com a empresa ativa.
3. Auditoria: convite aceito.

## Testes

- [x] InvitationFlowIT: preview mostra só empresa e nome; aceite com conta nova → 200 + sessão; segundo uso → 404; expirado → 410; sem aceitar termos → 422; senha fraca → 422
- [x] InvitationExistingAccountIT: sem login → 401; logado com o mesmo e-mail → ganha acesso à empresa B mantendo a A; logado com outro e-mail → 401

## Critérios de pronto

- [x] RF-04, RF-05 e RF-06 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Rotas públicas já cobertas pelo rate limit da tarefa 7.

**Feito (2026-12-21), notas para as próximas tarefas:**
- O preview devolve também `termsVersion` e `privacyVersion` vigentes (`easyescala.legal.*`, provisoriamente `"2026-12"`), para o frontend mandar de volta no aceite sem guardar as versões em código.
- O primeiro acesso a um convite vencido responde 410 e o marca como `EXPIRED`; daí em diante o mesmo link responde 404 (`invitation-invalid`).
- Conta existente sem sessão do mesmo e-mail → `401 login-required`. O aceite abre a sessão com a empresa do convite como ativa.
- `InvitationFixture.inviteAndReadToken(companyId, email)` cria o convite e devolve o token lido do e-mail.
