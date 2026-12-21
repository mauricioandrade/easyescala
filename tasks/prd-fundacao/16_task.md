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

- [x] AcceptInvitationView: inválido, expirado, conta nova com sucesso, termos não marcados bloqueiam o envio, senha fraca exibida no campo, conta existente pede login
- [x] Hooks e service com MSW

## Critérios de pronto

- [x] RF-04, RF-05 e RF-06 atendidos na interface
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

O texto definitivo dos termos é questão em aberto do PRD.

- O `api.ts` não precisou ser regenerado: ele foi gerado na tarefa 15, depois da última mudança no backend, e já traz `termsVersion`/`privacyVersion` no preview do convite.
- As versões aceitas vêm do backend (preview do convite, que lê `easyescala.legal.*`) e vão no corpo do aceite. As telas `/termos` e `/privacidade` mostram a versão que vem na URL (`?versao=`), porque o link no formulário do convite passa a versão do backend. Abertas sem o parâmetro, mostram só "Versão piloto". Não existe endpoint público com as versões. Se quiser as páginas sempre com a versão da config, sugestão: `GET /api/v1/public/legal-versions` (fora do escopo desta tarefa).
- Os textos dos termos e da política são provisórios, marcados como "versão piloto", e não são aconselhamento jurídico.
- Estados do aceite: carregando, inválido (404), expirado (410), falha com "Tentar de novo", conta nova (senha + confirmação + termos), conta existente sem login (link para entrar que volta ao convite), conta existente logada (só os termos) e conta logada diferente da do convite (401 `login-required` pede o login certo). `outdated-terms-version` mostra a mensagem do servidor.
- As rotas ficaram no `AppRoutes.tsx` (separado do `App.tsx` na tarefa 15).
- Ajustei de passagem três linhas > 120 caracteres nos testes da tarefa 15.
