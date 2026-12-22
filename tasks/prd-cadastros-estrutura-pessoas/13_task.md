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

- [x] StructureView: 4 estados; criar unidade e setor; erro de nome repetido no campo; arquivar recusado mostra o motivo
- [x] services com MSW

## Critérios de pronto

- [x] Critérios de aceitação RF-01 a RF-04 visíveis na tela
- [x] Comando de verificação passa: `cd frontend && npm test && npm run lint && npm run typecheck`
- [x] Revisão com `web-design-guidelines` sem problema grave
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Acessibilidade: foco no diálogo, rótulos, erros ligados ao campo (PRD §9).

- `DepartmentV1` do OpenAPI está errado em `types/api.ts`: o record aninhado `MemberV1.DepartmentV1` (identity) tem o mesmo nome do `DepartmentV1` de company, e o springdoc juntou os dois. Os tipos da tela estão escritos à mão em `types/structure.ts`. Corrigir no backend (renomear um dos records) numa tarefa futura.
- Arquivar pede confirmação; reativar é direto. Unidade arquivada mostra só "Reativar" e a lista de setores, sem edição.
- Os diálogos limpam o formulário ao abrir, para editar sempre com os dados atuais.
- Novo utilitário de teste `test/mocks/capture.ts` (`captureRequests`), reaproveitável pelas próximas telas.
