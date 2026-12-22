# Tarefa 13: Frontend: tela de Estrutura

| Campo | Valor |
|---|---|
| Depende de | 3, 12 |
| Paralelizável | sim (com 14 e 15) |
| Requisitos | RF-01, RF-02, RF-03, RF-04, RF-05 |
| Techspec | seção 6 |

## Objetivo

O admin gerencia unidades e setores numa tela, com arquivar/reativar e mensagens claras dos bloqueios.

## Arquivos

- **Criar:**
  - frontend/src/views/StructureView.tsx
  - frontend/src/views/StructureView.test.tsx
  - frontend/src/components/structure/EstablishmentCard.tsx
  - frontend/src/components/structure/EstablishmentDialog.tsx
  - frontend/src/components/structure/DepartmentDialog.tsx
  - frontend/src/services/establishmentService.ts
  - frontend/src/services/departmentService.ts
  - frontend/src/hooks/useEstablishments.ts
  - frontend/src/hooks/useEstablishmentActions.ts
  - frontend/src/hooks/useDepartmentOptions.ts
- **Alterar:**
  - frontend/src/AppRoutes.tsx
  - frontend/src/test/mocks/ (handlers MSW)
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. Carregar a skill `react-frontend` (e a `frontend-design` se precisar de direção visual).
2. Lista de unidades com os seus setores, filtro ativos/arquivados.
3. Diálogos de criar/editar unidade (nome, UF, município) e setor (nome).
4. Arquivar com `ConfirmDialog`; erros 409/422 mostrados com a mensagem do servidor (ex.: "há 2 funcionários ativos neste setor").
5. Estados: carregando, vazio, erro, sucesso.

## Testes

- [ ] StructureView: 4 estados; criar unidade e setor; erro de nome repetido no campo; arquivar recusado mostra o motivo
- [ ] services com MSW

## Critérios de pronto

- [ ] Critérios de aceitação RF-01 a RF-04 visíveis na tela
- [ ] Comando de verificação passa: `cd frontend && npm test && npm run lint && npm run typecheck`
- [ ] Revisão com `web-design-guidelines` sem problema grave
- [ ] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Acessibilidade: foco no diálogo, rótulos, erros ligados ao campo (PRD §9).
