# Tarefa 20: Correções do QA: sessão encerrada leva ao login e erros 4xx sem novas tentativas

| Campo | Valor |
|---|---|
| Depende de | 19 |
| Paralelizável | não |
| Requisitos | RF-08, RF-13, RF-15 (bugs 1 e 2 do `qa.md`) |
| Techspec | seção 6 |

## Objetivo

Quando a sessão termina no meio do uso, a próxima ação leva ao login com um aviso, sem ficar em "Carregando…". Erros 4xx aparecem na hora, sem novas tentativas.

## Arquivos

- **Criar:**
  - frontend/src/utils/queryClient.ts + teste
- **Alterar:**
  - frontend/src/App.tsx
- **Não tocar:** migrations já existentes, `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. `QueryClient` sem novas tentativas para erros 4xx (no máximo 2 para rede ou 5xx).
3. Em qualquer consulta ou ação que receba 401 `unauthenticated` ou `session-ended`: limpar a sessão em cache e os dados das telas, mostrar "Sua sessão foi encerrada. Entre de novo." e deixar o `RequireAuth` levar ao login. Outros 401 (senha errada, `login-required`) seguem como hoje.

## Testes

- [x] 404 não é tentado de novo; erro de rede é
- [x] 401 `session-ended` numa consulta leva ao login com o aviso
- [x] 401 `invalid-credentials` não tira a pessoa da tela

## Critérios de pronto

- [x] Bugs 1 e 2 do `qa.md` não se reproduzem no navegador
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

- `frontend/src/utils/queryClient.ts`: `retry` só para rede e 5xx (até 2 vezes); 401 `unauthenticated` ou `session-ended` em qualquer consulta ou ação limpa o cache, zera a sessão e mostra "Sua sessão foi encerrada. Entre de novo."; o `RequireAuth` leva ao login. 401 `invalid-credentials` e `login-required` não mudam nada.
- Reteste no navegador: admin desativado vai ao login em 128–228 ms com o aviso (antes: ~8 s e erro); empresa inexistente mostra "Empresa não encontrada." em ~1,2 s com o carregamento da página (antes: 8,2 s). Capturas `reteste-bug*.png` em `qa-evidencias/`.
- Achado durante o reteste, no código de teste (não no produto): no Playwright, `request.newContext()` e `browser.newContext()` herdam o `storageState` do projeto. Os contextos "sem login" do E2E (o visitante que aceita o convite em `support/api.ts` e o novo admin do onboarding) estavam usando a sessão do platform admin; ao aceitar um convite de conta nova, o backend troca o usuário da sessão atual para o novo admin (mesmo comportamento de aceitar logado como outra pessoa no mesmo navegador), e a sessão salva do platform admin deixava de valer. Os dois contextos agora começam sem cookies.
- Comportamento do produto a registrar: aceitar um convite de conta nova num navegador já logado troca a sessão para a conta nova. É o esperado (a pessoa passa a ser quem aceitou), mas fica a nota para a revisão.
