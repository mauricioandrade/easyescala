# Tarefa 16: Frontend: aceite de convite e termos

| Campo | Valor |
|---|---|
| Depende de | 9, 15 |
| Paralelizável | não |
| Requisitos | RF-04, RF-05, RF-06 |
| Techspec | seção 6 |

## Objetivo

A pessoa abre `/convite/{token}`, confere a empresa e o nome, cria a senha ou entra com a conta existente, aceita os termos e cai logada no app.

## Arquivos

- **Criar:**
  - frontend/src/services/invitationService.ts (parte pública) + teste
  - frontend/src/hooks/ (useInvitation, useAcceptInvitation) + testes
  - frontend/src/views/ (AcceptInvitationView, TermsView, PrivacyView) + testes
- **Alterar:**
  - frontend/src/App.tsx (rotas públicas)
  - frontend/src/types/api.ts (regenerado)
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Estados: carregando, convite inválido, expirado ("peça um novo ao administrador"), conta nova (senha + termos), conta existente (login e depois aceitar).
3. Termos e política com texto provisório marcado "versão piloto" e a versão vinda da config.

## Testes

- [ ] AcceptInvitationView: inválido, expirado, conta nova com sucesso, termos não marcados bloqueiam o envio, senha fraca exibida no campo, conta existente pede login
- [ ] Hooks e service com MSW

## Critérios de pronto

- [ ] RF-04, RF-05 e RF-06 atendidos na interface
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

O texto definitivo dos termos é questão em aberto do PRD.
