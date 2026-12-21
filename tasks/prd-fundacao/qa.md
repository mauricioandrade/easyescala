# QA: Fundação (empresas, acessos, convites, senha e assinatura)

Data: 2026-12-21 · Resultado: **REPROVADO** (1 bug médio que quebra o critério do RF-08 na tela; 1 bug baixo)

Ambiente: docker-compose (PostgreSQL 18, Mailpit), backend em `localhost:8080` com as migrations aplicadas, frontend `npm run dev` em `localhost:5173`, Chromium (Playwright 1.66). Os testes no navegador desta QA foram roteiros temporários do Playwright (não ficaram no repositório); as capturas estão em [`qa-evidencias/`](qa-evidencias/).

## Verificações automáticas

| Comando | Resultado |
|---|---|
| `cd backend && ./mvnw verify` | Passou: 180 testes (unidade + integração com Testcontainers), 0 falhas; JaCoCo 96,4% de linhas, 82,8% de ramos |
| `cd frontend && npm run lint` | Passou (0 avisos) |
| `cd frontend && npm run typecheck` | Passou |
| `cd frontend && npm run coverage` | Passou: 236 testes em 46 arquivos; 97,0% de linhas |
| `cd frontend && npm run build` | Passou |
| `cd e2e && npx playwright test` | Passou: 3/3 (login do platform admin, onboarding completo, esqueci a senha) |

## Critérios de aceitação

| Requisito | Critério | Resultado | Evidência |
|---|---|---|---|
| RF-01 | CNPJ válido e novo → empresa na lista em `TRIAL`, fim do teste = hoje + dias, convite `PENDING` | Passou | Lista: "Em teste", "20/01/2027" (21/12/2026 + 30), "Pendente", "0 de 25"; e-mail do convite chegou no Mailpit. `rf01-rf18-lista-empresa-em-teste.png` |
| RF-01 | Dígito verificador inválido ou CNPJ já cadastrado → recusa com o motivo, nada criado | Passou | "CNPJ inválido." e "Este CNPJ já está cadastrado." no campo; busca pelo CNPJ continua com 1 empresa. `rf01-cnpj-digito-invalido.png`, `rf01-cnpj-duplicado.png` |
| RF-02 | Empresa recém-criada tem 1 unidade e 1 setor padrão | Passou | Consulta de leitura no banco local: 1 `establishments` e 1 `departments` para cada empresa criada na QA; `CompanyServiceIT.shouldCreateCompanyWithExactlyOneDefaultEstablishmentAndDepartment` |
| RF-03 | Convite com mais de 72 h → "convite expirado" e `EXPIRED` | Não testável no navegador (exige esperar 72 h) | Coberto com relógio fixo: `InvitationFlowIT.shouldAnswerGoneWhenInvitationIsExpired`, `InvitationMailerIT.shouldEmailLinkAndStoreOnlyTheHashValidForSeventyTwoHours`; a tela "Convite expirado" tem teste de componente |
| RF-03 | Link já aceito, aberto de novo → recusado | Passou | "Este convite não é válido ou já foi usado." `rf03-link-ja-usado.png` |
| RF-04 | Link válido mostra o nome da empresa e do convidado, e nenhum outro dado | Passou | "Convite para QA Convite Ltda", "Olá, Admin QA"; o e-mail do convidado não aparece. `rf04-tela-do-convite.png` |
| RF-05 | Senha válida + termos → entra logado, convite `ACCEPTED`, versões registradas | Passou | Entra com a faixa "Teste grátis: 30 dias restantes"; `terms_acceptances` com `terms_version`/`privacy_version` 2026-12 e data. `rf05-aceito-logado-com-faixa.png` |
| RF-05 | Sem aceitar os termos → recusado | Passou | "Para continuar, aceite os termos de uso e a política de privacidade." `rf05-sem-aceite-dos-termos.png` |
| RF-06 | E-mail com conta na empresa A convidado por B → login e aceite, acesso a A e B com a mesma senha | Passou | Tela "Você já tem uma conta com este e-mail…" sem campos de senha nova; após "Entrar para aceitar" e "Aceitar convite", a pessoa entra em B e a escolha de empresa lista A e B. `rf06-convite-conta-existente.png`, `rf06-rf16-escolha-de-empresa.png` |
| RF-07 | Reenviar → link antigo deixa de funcionar e novo e-mail é enviado | Passou | Novo link no Mailpit; o antigo abre "Este convite não é válido ou já foi usado." |
| RF-07 | Cancelar → `REVOKED` e link deixa de funcionar | Passou | Linha com "Cancelado"; link recusado. `rf07-convites-cancelado-e-pendente.png` |
| RF-08 | Admin desativado: a próxima ação leva ao login e ele não entra mais nessa empresa | **Falhou** (parte da tela) | O backend encerra a sessão (próximas chamadas dão 401) e, ao entrar de novo, a pessoa vê "Você não tem acesso a nenhuma empresa no momento." (`rf08-desativado-sem-acesso.png`). Mas a próxima ação **não** leva ao login: a tela fica ~8 s em "Carregando…" e mostra "Não foi possível carregar · Entre para continuar." com "Tentar de novo" (`rf08-desativado-proxima-acao.png`). Só recarregar a página leva ao login. Ver bug 1 |
| RF-09 | Empresa com um único admin ativo → desativá-lo é recusado com mensagem | Passou | Recusa com "Você não pode desativar o seu próprio acesso." (`rf09-ultimo-admin.png`). Pela tela, o único admin ativo só pode tentar desativar a si mesmo, por isso a regra que responde é a de "próprio acesso"; a regra do último admin ativo (`last-active-admin`) está coberta no backend e na tela com MSW |
| RF-10 | Credenciais corretas → tela inicial do papel; após logout, voltar exige entrar de novo | Passou | Platform admin cai em "Empresas"; após "Sair", `/plataforma` leva a `/entrar`. `rf25-plataforma-apos-login.png`, `rf10-apos-logout-volta-ao-login.png` |
| RF-11 | Senha de 9 caracteres ou da lista de comuns → recusada com o motivo | Passou | "A senha precisa ter pelo menos 10 caracteres." e "Essa senha é muito comum e fácil de adivinhar. Escolha outra." (`qwertyuiop`). `rf11-senha-curta.png`, `rf11-senha-comum.png` |
| RF-12 | 5 erros seguidos → a 6ª, mesmo com a senha certa, é recusada; a mensagem não revela se o e-mail existe | Passou (bloqueio de 15 min: não testável no navegador) | A 6ª tentativa, com a senha certa, mostra "E-mail ou senha incorretos.", a mesma mensagem de um e-mail inexistente. `rf12-sexta-tentativa-com-senha-certa-recusada.png`; 15 min: `AuthLockoutIT.shouldLockAccountForFifteenMinutesAfterFiveWrongPasswords` |
| RF-13 | Sessão sem uso por 8 h → ação leva ao login | Não testável no navegador (exige esperar 8 h) | `SessionTimeoutIT.shouldExpireSessionAfterEightHoursWithoutUse` (o backend expira). Na tela vale o bug 1: a próxima ação mostra erro em vez de levar ao login |
| RF-14 | E-mail inexistente e existente → resposta idêntica na tela; só o existente recebe e-mail | Passou | Mesmo texto nos dois casos; Mailpit sem mensagem para o inexistente. `rf14-resposta-email-inexistente.png`, `rf14-resposta-email-existente.png` |
| RF-14 | Link com mais de 1 h ou já usado → recusado | Passou (já usado); mais de 1 h: não testável no navegador | "Este link de redefinição é inválido, já foi usado ou expirou." `rf14-link-ja-usado.png`; 1 h: `PasswordResetIT.shouldRejectLinkOlderThanOneHour` |
| RF-15 | Logado em dois navegadores, redefinir a senha em um → o outro volta ao login | Passou com ressalva | A sessão do outro navegador é encerrada no backend e, ao recarregar, ele vai para `/entrar`. Navegando pelo menu sem recarregar, ele vê o mesmo erro do bug 1. `rf15-outro-navegador-apos-redefinir.png` |
| RF-16 | Com acesso a A e B, ao trocar para B só vê dados de B | Passou | Convite criado na X não aparece na lista de convites da Y. `rf16-empresa-y-sem-dados-da-x.png` |
| RF-17 | Admin de A lendo ou alterando recurso de B → mesma resposta de "não encontrado" | Passou | Pela API com a sessão de outra empresa: `PATCH /members/{id de B}` → 404, `PATCH /members/{uuid inexistente}` → 404 com corpo idêntico, `DELETE /invitations/{id de B}` → 404; o membro de B continua `ACTIVE` |
| RF-17 | Admin da empresa usando funções do platform admin → recusado | Passou | `GET /api/v1/platform/companies` → 403 |
| RF-18 | 3 empresas com status diferentes, filtro `TRIAL` → só as em teste, com fim do teste e funcionários ativos (0) | Passou | Busca pela etiqueta + "Em teste" → 1 linha com "0 de 10"; sem filtro de status → 3. `rf18-filtro-em-teste.png` |
| RF-19 | `TRIAL` → `ACTIVE` com observação → histórico com autor, data, de/para e observação | Passou | "Situação: Em teste → Ativo", "Administrador da plataforma", 21/12/2026, "“Contrato assinado em QA.”"; sem observação: "Escreva o motivo da alteração." `rf19-historico-assinatura.png` |
| RF-20 | Reenviar o convite do primeiro admin → novo convite | Passou | "Convite reenviado para…", novo e-mail, link antigo recusado. `rf20-link-antigo-invalido.png` |
| RF-21 | Teste termina em 7 dias → cada admin ativo recebe aviso no app e e-mail, uma única vez | Não testável no navegador (depende do job diário e da data) | `TrialLifecycleIT.shouldWarnEachActiveAdminOnlyOnceWhenJobRunsTwice`; sino de avisos coberto por testes de componente e `NotificationControllerIT` |
| RF-22 | Teste vencido em `TRIAL` → `SUSPENDED` e histórico com a mudança do sistema | Não testável no navegador (depende do job diário e da data) | `TrialLifecycleIT.shouldSuspendOnTheDayAfterTrialEndsAndRecordSystemHistory` |
| RF-23 | Empresa `SUSPENDED`: convidar é recusado com "assinatura suspensa, fale com o suporte"; entrar e consultar continuam | Passou | Faixa "Assinatura suspensa, fale com o suporte…", lista de convites carregada, convite recusado com "Assinatura suspensa. Fale com o suporte para voltar a fazer alterações." `rf23-suspensa-somente-leitura.png` |
| RF-24 | `TRIAL` com 5 dias restantes → "teste grátis: 5 dias restantes" | Passou | Fim do teste mudado para 26/12/2026 → "Teste grátis: 5 dias restantes". `rf24-faixa-5-dias.png` |
| RF-25 | Platform admin entra com as credenciais da instalação; não há tela pública de cadastro | Passou | Login com `EASYESCALA_BOOTSTRAP_ADMIN_*` abre "Empresas"; nenhuma rota ou link de cadastro público. `rf25-plataforma-apos-login.png` |

Resumo: 26 critérios passaram (1 com ressalva), 1 falhou, 5 não são testáveis no navegador por dependerem de tempo (cobertos por testes de integração com relógio fixo).

## Bugs encontrados

| # | Descrição | Passos para reproduzir | Severidade |
|---|---|---|---|
| 1 | Quando a sessão termina no meio do uso (admin desativado, sessão expirada, senha redefinida em outro navegador), o app não leva ao login: a tela fica ~8 s em "Carregando…" (o TanStack Query tenta de novo 3 vezes o 401) e mostra "Não foi possível carregar · Entre para continuar." com "Tentar de novo". A sessão em cache (`staleTime`) mantém o menu e o nome da pessoa na tela. Só recarregar a página leva ao login. Quebra o critério do RF-08 e afeta RF-13 e RF-15. | 1. Admin A e admin B logados em navegadores diferentes. 2. A desativa B em Administradores. 3. No navegador de B, clique em "Administradores" sem recarregar. | Média |
| 2 | Toda consulta que falha com 4xx (ex.: 404) é tentada de novo 3 vezes antes de mostrar o erro: a página de uma empresa inexistente fica 8,2 s em "Carregando…" antes de "Empresa não encontrada." O `QueryClient` usa o `retry` padrão para qualquer erro. | Entrar como platform admin e abrir `/plataforma/empresas/00000000-0000-0000-0000-000000000000`. | Baixa |

Os dois têm a mesma origem (a configuração de `retry` do `QueryClient` em `frontend/src/App.tsx` e a falta de tratamento global do 401) e podem virar uma tarefa só.

## Observações de UX e acessibilidade

- **Teclado:** no login a ordem de foco é e-mail → senha → "Mostrar senha" → "Entrar" → "Esqueci minha senha"; Enter envia o formulário.
- **Erros de formulário:** o campo inválido recebe `aria-invalid="true"` e `aria-describedby` apontando para a mensagem ("Informe um e-mail válido."). `a11y-login-erros-nos-campos.png`
- **Celular (390 × 844):** login, convite, esqueci a senha e link inválido sem rolagem horizontal e legíveis. `mobile-*.png`
- **Estados de tela:** vazio com filtro ("Nenhuma empresa encontrada com esse filtro.") e "Empresa não encontrada." conferidos no navegador; carregando, erro com "Tentar de novo" e vazio sem filtro ("Cadastrar a primeira empresa") cobertos pelos testes de componente.
- **Contraste WCAG AA:** não testável nesta QA: o projeto não tem ferramenta de auditoria (ex.: axe) e não instalei dependência. Visualmente, os textos cinza claros (descrições e "dimColor") merecem conferência na revisão.
- **Aceite de convite com conta existente:** depois do aceite, a pessoa entra direto na empresa nova, com "Trocar empresa" no menu. Bom comportamento, apenas diferente do que a escrita do RF-16 sugere ("deve escolher").
- **RF-09:** a mensagem que o usuário vê é a de "próprio acesso", não a de "último administrador ativo" (ver tabela). Não é defeito.
- **Achados da tarefa 19, já resolvidos ou fora do produto:**
  - O 403 de CSRF no primeiro login foi corrigido no commit `c871f32` e conferido de novo nesta QA.
  - O limite de 20 chamadas por minuto nas rotas públicas (429 ao repetir a suíte E2E em sequência) é o comportamento esperado.
  - O relatório de falha do Playwright (`e2e/test-results/`) mostra o valor dos campos, inclusive senhas. É um cuidado de quem roda os testes, não um defeito do produto.

## Reteste após a tarefa 20 (2026-12-21)

| Bug | Resultado | Evidência |
|---|---|---|
| 1. Sessão encerrada no meio do uso não levava ao login | Corrigido: o admin desativado, na próxima ação, vai a `/entrar` em 128–228 ms com o aviso "Sua sessão foi encerrada. Entre de novo." | `reteste-bug1-sessao-encerrada-vai-ao-login.png` |
| 2. Erros 4xx tentados de novo 3 vezes | Corrigido: "Empresa não encontrada." aparece em ~1,2 s, contando o carregamento da página | `reteste-bug2-nao-encontrada-na-hora.png` |

Com o bug 1 corrigido, o critério do RF-08 passa, e a ressalva de tela do RF-13 e do RF-15 deixa de valer (a próxima ação leva ao login). Verificações depois da correção: `npm run lint`, `npm run typecheck`, `npm test` (244 testes, 97,1% de linhas), `npm run build` e `npx playwright test` (3/3) passaram.

**Resultado após o reteste: APROVADO.**
