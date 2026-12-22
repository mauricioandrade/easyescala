# Tarefa 17: Frontend: Meus dados

| Campo | Valor |
|---|---|
| Depende de | 11, 12 |
| Paralelizável | sim (com 16) |
| Requisitos | RF-30, RF-31 |
| Techspec | seção 6 |

## Objetivo

O funcionário entra e vê os próprios dados com o aviso de escala não publicada; gestor/admin que também é funcionário acessa "Meus dados" pelo menu.

## Arquivos

- **Criar:**
  - frontend/src/views/MyEmployeeView.tsx
  - frontend/src/views/MyEmployeeView.test.tsx
  - frontend/src/services/meService.ts
  - frontend/src/hooks/useMyEmployee.ts
- **Alterar:**
  - frontend/src/components/AppNav.tsx (item Meus dados para admin/gestor quando houver cadastro)
  - frontend/src/AppRoutes.tsx
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Tela de leitura: nome, cargo, setor, unidade e "sua escala ainda não foi publicada"; boa no celular.
3. 404 → "você ainda não está ligado a um cadastro de funcionário".
4. Menu: "Meus dados" para admin/gestor só se `GET /me/employee` responder 200.

## Testes

- [x] MyEmployeeView: carregando, 404 (vazio), erro, sucesso
- [x] AppNav: item aparece só com cadastro

## Critérios de pronto

- [x] RF-30 e RF-31 na tela
- [x] Comando de verificação passa: `cd frontend && npm test && npm run lint && npm run typecheck`
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Sem edição dos próprios dados (fora do escopo).

- O menu usa o hook `useNavItems`: para admin/gestor consulta `GET /me/employee` (chave inclui a empresa ativa) e só adiciona "Meus dados" com resposta 200. O handler padrão do MSW responde 404.
- `UpcomingView` (placeholder) foi removida: era usada só nesta rota.
- Helper de teste `renderAuthenticated` (tela dentro do `RequireAuth`).
