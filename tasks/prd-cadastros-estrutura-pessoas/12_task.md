# Tarefa 12: Frontend: base de papéis, ETag, limite e tipos da API

| Campo | Valor |
|---|---|
| Depende de | 5, 8 |
| Paralelizável | sim (com 9) |
| Requisitos | RF-21, RF-27 |
| Techspec | seção 6 |

## Objetivo

O frontend sabe trabalhar com os três papéis da empresa (menu, rotas e tela inicial), envia `If-Match` e mostra o indicador "N de M funcionários".

## Arquivos

- **Criar:**
  - frontend/src/components/RequireRole.tsx
  - frontend/src/components/EmployeeLimitIndicator.tsx
  - frontend/src/components/EmployeeLimitIndicator.test.tsx
  - frontend/src/components/RequireRole.test.tsx
- **Alterar:**
  - frontend/src/types/api.ts (regenerado)
  - frontend/src/services/apiClient.ts (ETag / If-Match)
  - frontend/src/services/subscriptionService.ts
  - frontend/src/components/AppNav.tsx
  - frontend/src/components/AppHeader.tsx
  - frontend/src/AppRoutes.tsx
  - frontend/src/components/RequireCompanyAdmin.tsx (substituído por RequireRole)
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. Carregar a skill `react-frontend` antes de escrever código.
2. Regenerar os tipos com `npm run generate:api` (backend rodando; se não der, pedir ao usuário).
3. `apiClient`: ler `ETag` das respostas e aceitar `ifMatch` nas chamadas; `412` vira mensagem "alguém alterou antes, recarregue".
4. `RequireRole roles=[...]` no lugar de `RequireCompanyAdmin`.
5. `AppNav` por papel (admin: Estrutura, Funcionários, Gestores, Administradores; gestor: Funcionários; funcionário: Meus dados) e redirecionamento da tela inicial por papel; rotas novas apontando para telas provisórias.
6. `EmployeeLimitIndicator` no `AppHeader` para admin e gestor, com aviso a partir de 90%.

## Testes

- [x] RequireRole: papel permitido vê, outro é redirecionado
- [x] AppNav: itens por papel
- [x] EmployeeLimitIndicator: 9/10 com aviso, 8/10 sem aviso, carregando e erro
- [x] apiClient: envia If-Match e trata 412

## Critérios de pronto

- [x] RF-21 e RF-27 no frontend
- [x] Comando de verificação passa: `cd frontend && npm test && npm run lint && npm run typecheck`
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Seguir os componentes que já existem (`QueryState`, `ProblemAlert`). Nada de regra trabalhista no frontend.

- Tipos regenerados sem subir o backend contra o banco local (o que aplicaria V7–V9): o OpenAPI foi exportado por um teste temporário com Testcontainers (apagado depois) e passado ao `openapi-typescript`. Antes do E2E, rode `npm run generate:api` com o backend no ar para confirmar que não há diferença.
- Tela inicial por papel: `/` virou `HomeRedirect` (admin e gestor → `/funcionarios`; funcionário → `/meus-dados`); a `HomeView` ("Olá, ...") saiu. O item "Início" saiu do menu das empresas.
- Telas provisórias: `UpcomingView` (título + "chega nas próximas etapas") em `/estrutura`, `/gestores`, `/funcionarios` e `/meus-dados`; as tarefas 13 a 17 trocam por telas reais.
- `apiClient`: `ifMatch` em `RequestOptions` e `requestVersioned` (devolve `{ data, etag }`). `errorMessage` devolve `STALE_DATA` para 412. A tela de assinatura do platform admin manteve a mensagem dela.
- Papéis em `utils/roles.ts`: `ADMIN_ONLY`, `MANAGEMENT_ROLES`, `ALL_COMPANY_ROLES`.
- "Meus dados" no menu de admin/gestor quando `GET /me/employee` responder 200 fica para a tarefa 17.
