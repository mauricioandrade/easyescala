# Tarefa 17: Frontend: área do admin (membros, convites, faixa do teste e avisos)

| Campo | Valor |
|---|---|
| Depende de | 11, 13, 16 |
| Paralelizável | não |
| Requisitos | RF-07, RF-08, RF-09, RF-23, RF-24, RF-21 |
| Techspec | seção 6 |

## Objetivo

O admin da empresa gerencia admins e convites, vê a faixa do teste e os avisos no sino, e recebe a mensagem de assinatura suspensa ao tentar alterar algo.

## Arquivos

- **Criar:**
  - frontend/src/services/ (memberService, invitationService parte admin, subscriptionService, notificationService) + testes
  - frontend/src/hooks/ (useMembers, useInvitations, useSubscription, useNotifications) + testes
  - frontend/src/components/ (TrialBanner, NotificationBell, StatusBadge, DataTable) + testes
  - frontend/src/views/AdminMembersView.tsx + teste
- **Alterar:**
  - frontend/src/App.tsx
  - frontend/src/components/AppShell.tsx
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. AdminMembersView: abas "Admins" e "Convites"; convidar (diálogo), reenviar, cancelar, desativar/reativar com confirmação; erros 409/422 exibidos.
3. TrialBanner: "teste grátis: N dias restantes"; suspensa: "assinatura suspensa, fale com o suporte".
4. NotificationBell: contador de não lidos, lista, marcar como lido.
5. Erro 403 `subscription-suspended` vira uma mensagem clara em qualquer ação.

## Testes

- [ ] AdminMembersView: 4 estados; convidar com sucesso e com 409; desativar o último admin mostra o erro
- [ ] TrialBanner: dias restantes; suspensa
- [ ] NotificationBell: contador e marcar como lido
- [ ] Services e hooks com MSW

## Critérios de pronto

- [ ] RF-07, RF-08, RF-09 e RF-24 atendidos na interface
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

Use `DataTable` genérico, reaproveitado na tarefa 18.
