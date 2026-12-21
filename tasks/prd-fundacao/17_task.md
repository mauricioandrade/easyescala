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

- [x] AdminMembersView: 4 estados; convidar com sucesso e com 409; desativar o último admin mostra o erro
- [x] TrialBanner: dias restantes; suspensa
- [x] NotificationBell: contador e marcar como lido
- [x] Services e hooks com MSW

## Critérios de pronto

- [x] RF-07, RF-08, RF-09 e RF-24 atendidos na interface
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

Use `DataTable` genérico, reaproveitado na tarefa 18.

- Peças genéricas prontas para a tarefa 18: `DataTable` (colunas tipadas), `Pagination`, `QueryState` (carregando, erro com "Tentar de novo", vazio), `StatusBadge` (rótulos em português de membros, convites e assinatura), `ConfirmDialog`, `Tabs` e o tipo `Page<T>`.
- Rota `/admin/membros` (item "Administradores" no menu) protegida pelo novo guard `RequireCompanyAdmin`. As rotas ficam no `AppRoutes.tsx`; o `App.tsx` não mudou.
- A faixa do teste só aparece para admin da empresa (o endpoint `/subscription` é só dele). Mostra "Teste grátis: N dias restantes" (com singular e "último dia") e, se suspensa ou cancelada, "Assinatura suspensa, fale com o suporte". Para `ACTIVE` e `PAST_DUE` não aparece nada: o PRD não define texto para atraso.
- O sino mostra o contador de não lidos (o `totalElements` da lista `unread=true`), lista até 10, marca como lido e atualiza a cada 60 s.
- O 403 `subscription-suspended` vira sempre "Assinatura suspensa. Fale com o suporte para voltar a fazer alterações.", em qualquer ação que mostre erro (`errorMessage`).
- Os botões de ação das tabelas usam `aria-label` com o nome da pessoa ("Desativar Maria Souza"): com `<span sr-only>` o nome acessível saía colado.
- Mensagens de sucesso por toast (`sonner`, que já estava no projeto). Troquei o "Close" do `ui/dialog` (shadcn) por "Fechar".
