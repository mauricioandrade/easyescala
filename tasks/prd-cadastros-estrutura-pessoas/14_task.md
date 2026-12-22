# Tarefa 14: Frontend: tela de Gestores

| Campo | Valor |
|---|---|
| Depende de | 5, 12 |
| Paralelizável | sim (com 13 e 15) |
| Requisitos | RF-23, RF-24, RF-25 |
| Techspec | seção 6 |

## Objetivo

O admin convida gestores escolhendo setores, edita os setores, reenvia/cancela convites e desativa/reativa gestores.

## Arquivos

- **Criar:**
  - frontend/src/views/ManagersView.tsx
  - frontend/src/views/ManagersView.test.tsx
  - frontend/src/components/manager/ManagerInviteDialog.tsx
  - frontend/src/components/manager/ManagerDepartmentsDialog.tsx
  - frontend/src/components/manager/DepartmentCheckboxList.tsx
  - frontend/src/components/manager/managerColumns.tsx
  - frontend/src/hooks/useManagers.ts
  - frontend/src/hooks/useManagerDepartments.ts
- **Alterar:**
  - frontend/src/services/invitationService.ts
  - frontend/src/services/memberService.ts
  - frontend/src/components/admin/ (InvitationsPanel/InviteDialog filtram role=COMPANY_ADMIN)
  - frontend/src/AppRoutes.tsx
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Lista de gestores com setores e situação + convites pendentes de gestor.
3. Convite com nome, e-mail e setores (checkboxes nativos, ≥1).
4. Editar setores, desativar/reativar (reaproveitar `useAdminStatusActions`/`ConfirmDialog`), reenviar/cancelar convite.
5. A tela de administradores passa a mostrar só convites `COMPANY_ADMIN`.

## Testes

- [ ] ManagersView: 4 estados; convite sem setor bloqueado pelo formulário; `409 already-member` exibido; editar setores
- [ ] Tela de administradores continua passando nos testes existentes

## Critérios de pronto

- [ ] RF-23 a RF-25 na tela
- [ ] Comando de verificação passa: `cd frontend && npm test && npm run lint && npm run typecheck`
- [ ] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Referência: `components/admin/*`.
