# Tarefa 15: Frontend: login, escolha de empresa, layout e senha

| Campo | Valor |
|---|---|
| Depende de | 2, 7, 10 |
| Paralelizável | sim (com 14) |
| Requisitos | RF-10, RF-11, RF-12, RF-13, RF-14, RF-15, RF-16 |
| Techspec | seção 6 |

## Objetivo

O usuário entra, escolhe a empresa, navega num layout por papel, sai, troca e redefine a senha; as rotas são protegidas por guards.

## Arquivos

- **Criar:**
  - frontend/src/types/api.ts (gerado)
  - frontend/src/services/ (authService, passwordResetService) + testes
  - frontend/src/hooks/ (useSession, useLogin, useLogout, useSwitchCompany, useChangePassword, usePasswordReset) + testes
  - frontend/src/components/ (AppShell, RequireAuth, RequirePlatformAdmin, RequireActiveCompany, PasswordField, ProblemAlert) + testes
  - frontend/src/views/ (LoginView, SelectCompanyView, ForgotPasswordView, ResetPasswordView, HomeView) + testes
- **Alterar:**
  - frontend/src/App.tsx (rotas)
  - frontend/src/test/mocks/handlers.ts
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Gerar `src/types/api.ts` com o backend rodando (peça para eu subir, se necessário).
3. Login com React Hook Form + Zod; erro 401 genérico; 429 com mensagem "muitas tentativas".
4. Depois do login: uma empresa → início; várias → `SelectCompanyView`; platform admin → área da plataforma.
5. `PasswordField` mostra as regras (mínimo 10 caracteres) e o erro do servidor no campo.
6. Guards redirecionam para o login (preservando o destino) e para a escolha de empresa.

## Testes

- [x] Services com MSW (URL, método, corpo, erros)
- [x] Hooks com renderHook (carregando, sucesso, erro)
- [x] LoginView: envia, mostra erro genérico, redireciona por papel
- [x] SelectCompanyView: lista e troca
- [x] ForgotPasswordView: sempre mostra a mensagem neutra
- [x] ResetPasswordView: token inválido mostra o aviso; senha fraca mostra o motivo
- [x] Guards: sem sessão → login

## Critérios de pronto

- [x] Telas com os estados carregando, vazio, erro e sucesso; navegáveis por teclado; rótulos e erros acessíveis
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

O frontend nunca guarda credencial em `localStorage`; a sessão é o cookie.

- `src/types/api.ts` foi gerado sem subir o backend: um teste temporário com Testcontainers salvou o `/v3/api-docs` num arquivo, e o `openapi-typescript` leu esse arquivo. O teste foi apagado depois. O springdoc marca os campos de resposta como opcionais, então a sessão usa um tipo próprio (`types/session.ts`); os tipos de requisição vêm do `api.ts`.
- Rotas em português: `/entrar`, `/esqueci-senha`, `/redefinir-senha/:token` (o mesmo caminho do e-mail do backend), `/escolher-empresa`, `/senha`, `/` e `/plataforma`. Constantes em `utils/sessionRoutes.ts`.
- Criei também `ChangePasswordView` (a tarefa pede a troca de senha, mas não lista a tela) e alguns componentes pequenos para respeitar o limite de 30 linhas (`TextField`, `FieldMessage`, `FormAlert`, `SubmitButton`, `AuthCard`, `AppHeader`, `AppNav`, `LogoutButton`, `CompanyChoiceList`, `NewPasswordFields`, `ResetPasswordForm`, `InvalidResetLink`, `ViewErrorFallback`). A lógica de cada formulário fica num hook `use...Form`.
- `/plataforma` mostra por enquanto a `HomeView` com um texto provisório; a tarefa 18 troca pela lista de empresas.
- `apiClient` passou a aceitar resposta sem corpo com qualquer status (o pedido de redefinição devolve 202 vazio).
- O `QueryClient` agora é criado dentro do `App` (`useState`), e não no módulo, para não vazar cache entre instâncias (apareceu nos testes).
- Usei o `cn` do projeto em vez de `clsx`, que só existe como dependência transitiva. Não adicionei dependência.
- Fora do escopo, anotado: a linha 35 do `apiClient.ts` e a linha 67 do `apiClient.test.ts` já passavam de 120 caracteres.
