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

- [ ] Services com MSW (URL, método, corpo, erros)
- [ ] Hooks com renderHook (carregando, sucesso, erro)
- [ ] LoginView: envia, mostra erro genérico, redireciona por papel
- [ ] SelectCompanyView: lista e troca
- [ ] ForgotPasswordView: sempre mostra a mensagem neutra
- [ ] ResetPasswordView: token inválido mostra o aviso; senha fraca mostra o motivo
- [ ] Guards: sem sessão → login

## Critérios de pronto

- [ ] Telas com os estados carregando, vazio, erro e sucesso; navegáveis por teclado; rótulos e erros acessíveis
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

O frontend nunca guarda credencial em `localStorage`; a sessão é o cookie.
