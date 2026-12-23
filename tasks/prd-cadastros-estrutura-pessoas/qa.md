# QA: Cadastros de estrutura e pessoas

Data: 2026-12-22 · Resultado: APROVADO (com 1 divergência de baixa severidade para decidir)

Ambiente: branch `feat/cadastros-estrutura-pessoas` (commit 0041bce), docker-compose + backend + frontend locais, migrations V7–V9 aplicadas pelo usuário. Testes no navegador com Playwright: suíte E2E do projeto e roteiros avulsos de QA (fora do repositório), com capturas de tela.

## Verificações automáticas

| Comando | Resultado |
|---|---|
| `cd backend && ./mvnw verify` | BUILD SUCCESS: 116 testes de unidade, 259 de integração (Testcontainers), cobertura atingida, `ModularityTest` verde |
| `cd frontend && npm run lint` | sem avisos |
| `cd frontend && npm run typecheck` | sem erros |
| `cd frontend && npx vitest run --coverage` | 64 arquivos, 335 testes; linhas 95,8%, branches 90,5% |
| `cd frontend && npm run build` | build ok |
| `cd e2e && npx playwright test` | 4 testes verdes (incluindo `cadastros.spec.ts`), rodado 2 vezes seguidas |
| Roteiros de QA no navegador (`qa.spec.ts`, `qa2.spec.ts`, `qa3.spec.ts`) | verdes, 11 capturas |

## Critérios de aceitação

| Requisito | Critério | Resultado | Evidência |
|---|---|---|---|
| RF-01 / RF-02 | Criar unidade "Filial Centro" com UF e município e nela o setor "Caixa"; aparecem nas listas e no cadastro | passou | Navegador: unidade e setor criados, setor escolhido no cadastro ("Filial Centro · Caixa"); `StructureControllerIT` |
| RF-03 | "Pista" repetido na mesma unidade recusado; em outra unidade aceito | passou | Navegador: "Já existe um setor com este nome nesta unidade." no campo; mesmo nome aceito na unidade Principal; `shouldAcceptSameDepartmentNameInDifferentEstablishments` |
| RF-04 | Setor com 2 ativos não arquiva, com a quantidade | passou | Navegador: "Não é possível arquivar: há 2 funcionários ativos. Transfira ou desligue antes."; `shouldReportBlockingEmployeesWhenArchivingDepartment` |
| RF-04 | Último setor ativo não arquiva | passou | `shouldRefuseArchivingLastActiveDepartment`, `shouldRefuseArchivingLastActiveEstablishment` |
| RF-04 | Setor arquivado some do cadastro e volta ao reativar | passou | `shouldHideArchivedDepartmentWhenLookingForActiveOnes`, `shouldTreatArchivedDepartmentAsMissing`, `StructureView.actions.test` |
| RF-05 | Gestor com A e B perde B quando B é arquivado | passou | `shouldRemoveArchivedDepartmentFromManagerScopeOnNextRequest`, `shouldRemoveArchivedDepartmentFromPendingManagerInvitation` |
| RF-06 | Admissão hoje: aparece ativo e a contagem sobe 1 | passou | E2E: "1 de 10 funcionários" depois do cadastro; `shouldCreateActiveEmployeeWithLocationAndEtag` |
| RF-06 | Admissão futura: "admissão futura", contagem só sobe na data | passou | `shouldCreateEmployeeWithFutureAdmission`, `EmployeeLimitPeakTest`, `EmployeeDetailView.test` ("Admissão futura") |
| RF-07 | CPF com dígito inválido recusado | passou | Navegador: "CPF inválido." no campo; `shouldRejectInvalidCpf` |
| RF-07 | CPF de desligado indica readmissão | passou | `shouldPointToDismissedEmployeeWhenCpfIsReused`, `EmployeeCreateView.errors.test` (link para o cadastro) |
| RF-07 | Mesmo CPF em duas empresas aceito | passou | Roteiro `qa3`: 201 nas duas empresas |
| RF-08 | E-mail de outro ativo recusado | passou | `shouldRejectEmailOfAnotherActiveEmployee`, `shouldRejectEmailOfActiveEmployee` |
| RF-09 | 43 h com limite de 42 h: salva e avisa com a fonte; 42 h sem aviso | passou | Navegador: aviso "passa do limite de 42 h semanais da lei em vigor em 22/12/2026 … Fonte: Emenda Constitucional 141/2026"; `shouldWarnWhenContractIsAboveLimitInForce`, `shouldNotWarnWhenContractEqualsLimit` |
| RF-09 | Admissão em 2028-01-10 usa o limite de 40 h | passou | `shouldUseLimitInForceOnFutureAdmissionDate`, `shouldReturnWeeklyLimitInForceWhenDateIsAroundLawChanges` |
| RF-10 | Busca por parte do nome; CPF mascarado | passou | Navegador: busca "carla" com 1 linha e CPF `***.xxx.xxx-**`; `shouldFindByPartOfNameIgnoringCaseWithMaskedCpf`, `shouldFindByCpfDigitsTypedWithPunctuation` |
| RF-10 | Desligado só no filtro "desligados" | passou | `shouldShowDismissedEmployeeOnlyWithDismissedFilter` |
| RF-11 | Editar dados | passou | `shouldUpdateDataAndReturnNewEtagWithRecalculatedWarning`, `EmployeeEditView.test` |
| RF-12 | Transferência com início amanhã: hoje em A, amanhã em B, histórico | passou | `shouldKeepCurrentDepartmentUntilTransferStarts`, `EmployeeDetailView.actions.test` |
| RF-12 | Gestor não transfere para setor fora do escopo | passou | `shouldHideDestinationOutsideManagerScope` (404) |
| RF-12 | Data no passado recusada | passou | Navegador: "A data de início da transferência não pode ser no passado." no diálogo; `shouldRejectStartDateInThePast` |
| RF-13 | Cancelar transferência futura | passou | `shouldCancelPendingTransfer`, `EmployeeDetailView.test` |
| RF-14 | Histórico de setores e vínculos | passou | Navegador: seção "Histórico" com setores e vínculos; `shouldReadmitWithNewEmploymentInHistory` |
| RF-15 / RF-16 | Desligado hoje: contagem cai e acesso acaba a partir de amanhã | passou | `shouldKeepEmployeeActiveUntilTheEndOfTheDismissalDay`, `shouldEndEmployeeAccessOnTheDayAfterDismissalOnlyOnce`, `shouldInvalidateLinkWhenEmployeeIsDismissed` |
| RF-15 | Desligamento futuro: segue ativo até a data | passou | Navegador: "Desligamento em 29/12/2026" com situação Ativo; `EmploymentAccessJobIT` |
| RF-17 | Cancelar desligamento futuro | passou | Navegador: confirmação e cancelamento; `shouldCancelFutureDismissal`, `shouldRefuseCancellingDismissalThatAlreadyHappened` |
| RF-18 | Readmitir com dois vínculos no histórico; admissão antes do desligamento recusada | passou | `shouldReadmitWithNewEmploymentInHistory`, `shouldRejectAdmissionOnOrBeforeLastDismissal` |
| RF-19 | Limite 10 com 10 ativos: cadastro e readmissão bloqueados com a mensagem | passou | Navegador: "Seu plano permite 10 funcionários; fale com o suporte."; `shouldBlockNewEmployeeWhenLimitIsReached`, `shouldRejectReadmissionWhenPlanIsFull`, `shouldLetOnlyOneOfTwoSimultaneousAdmissionsTakeTheLastSeat` |
| RF-19 | Pico com admissão futura conta; com folga aceita | passou | `EmployeeLimitPeakTest`, `shouldAcceptFutureAdmissionWhileThereIsRoom` |
| RF-20 | Acima do limite: editar, transferir, desligar e convidar funcionam | passou | `shouldKeepEditingWhenCompanyIsAboveReducedLimit`; roteiro de QA desligou e cancelou o desligamento com a empresa no limite (10 de 10) |
| RF-21 | "9 de 10" com aviso; 8 sem aviso; gestor também vê | passou | Navegador: "9 de 10 funcionários · perto do limite do plano" com ícone; gestor vê o indicador; `EmployeeLimitIndicator.test`, `shouldLetManagerReadSubscription` |
| RF-22 | Platform admin vê a contagem real | passou | Roteiro `qa2`: `activeEmployees: 2` na lista; `shouldShowRealCountOfActiveEmployees` |
| RF-23 / RF-25 | Convite de gestor do setor A; ao aceitar vê só A | passou | E2E e `qa2`: gestora vê só "Pista" (API devolve `["Pista"]`); `shouldSeeOnlyAssignedDepartmentsWhenManagerAcceptsInvitation` |
| RF-23 / RF-25 | E-mail de admin recusado; convite sem setor recusado | passou | `shouldRejectManagerInvitationForCurrentAdmin`, `shouldRejectManagerInvitationWithoutDepartments` |
| RF-24 | Troca de escopo vale na próxima ação, com histórico | passou | `shouldApplyNewDepartmentsOnManagerNextRequest`, `shouldRecordHistoryWithAuthorAndNoteWhenChanging` |
| RF-24 | Gestor desativado vai ao login na próxima ação | passou | Roteiro `qa2`: depois de desativar, a sessão do gestor foi para `/entrar`; `shouldEndManagerSessionWhenDeactivated` |
| RF-26 | Gestor de A contra funcionário de B em todas as ações → "não encontrado" | passou | `EmployeeScopeIsolationIT`, `EmployeeListScopeIsolationIT`, `EmployeeTransferScopeIT`, `EmploymentScopeIT`, `EmployeeInvitationScopeIT` (404 em todas) |
| RF-27 | Gestor não cria setor, não lista gestores nem convida admin; itens fora do menu | passou com ressalva | Navegador: menu do gestor só com "Funcionários"; `/estrutura` volta para `/funcionarios`. API responde **403**, e o PRD pede "recusa como inexistente" (bug 1) |
| RF-28 | Convidar, reenviar e cancelar convite de funcionário; sem e-mail, botão indisponível com explicação | passou | E2E: gestora convida e a funcionária entra; navegador: "Cadastre o e-mail do funcionário para enviar o convite." com o botão desabilitado; `EmployeeInvitationIT`, `EmployeeInvitationRevocationIT`, `AppAccessCard.test` |
| RF-29 | Trocar e-mail invalida o link | passou | `shouldInvalidateLinkWhenEmailChanges` |
| RF-30 | Funcionário vê nome, cargo, setor, unidade e "sua escala ainda não foi publicada" | passou | E2E: "Meus dados" com o aviso; `shouldReturnOnlyOwnDataWhenEmployeeReadsMyEmployee`, `MyEmployeeView.test` |
| RF-30 | Funcionário em dados de outro ou listas → "não encontrado" | passou com ressalva | `/api/v1/employees/**` responde **403** (`shouldForbidEmployeeOnCompanyEmployeeRoutes`); não há rota por id acessível ao funcionário (bug 1) |
| RF-31 | Gestor também funcionário acessa as duas coisas com um login | passou | `shouldKeepManagerMembershipWhenManagerAcceptsEmployeeInvitation`; `AppNav.test` ("Meus dados" só com cadastro) |
| RF-32 | Empresa `SUSPENDED` somente leitura | passou | `shouldRefuseStructureWritesWhenSubscriptionIsSuspended`, `shouldRefuseWritesWithClearMessageWhenSubscriptionIsSuspended`, `shouldKeepReadsWorkingWhenSubscriptionIsSuspended` |

## Bugs encontrados

| # | Descrição | Passos para reproduzir | Severidade |
|---|---|---|---|
| 1 | Divergência PRD × techspec: o PRD (RF-27, RF-30) pede que o acesso fora do papel seja recusado "como inexistente" (404). O backend responde 403, como decidido na techspec (§8, autorização por rota no `SecurityConfig`). A tela já esconde os itens e redireciona, então o usuário comum não vê diferença. | Logar como gestor e chamar `GET /api/v1/members?role=MANAGER` ou `POST /api/v1/departments` → 403. Logar como funcionário e chamar `GET /api/v1/employees` → 403. | Baixa (decisão de produto: manter 403 e ajustar o PRD, ou trocar para 404) |

## Observações de UX e acessibilidade

- **Teclado:** "Nova unidade" abre com Tab + Enter; Esc fecha o diálogo. Campos com `label`; erros aparecem junto do campo (`aria-invalid`, `aria-describedby`). O botão "Convidar para o app" desabilitado é descrito pela explicação (`aria-describedby`).
- **Estados:** carregando, vazio, erro e sucesso cobertos nas telas novas (Estrutura, Gestores, Funcionários, detalhe, Meus dados), com testes de componente.
- **Dados alterados por outra pessoa demoram a aparecer.** O `staleTime` global de 30 s (da Fundação) segura a tela: quem acabou de abrir uma lista só vê a mudança após 30 s ou ao recarregar. Exemplos: o admin abriu "Gestores" antes de o gestor aceitar e continuou vendo "Nenhum gestor ainda"; o contador do cabeçalho também. Mudanças feitas na própria tela atualizam na hora. Sugestão: refetch ao focar a janela ou `staleTime` menor nessas listas.
- **OpenAPI:** os dois records `DepartmentV1` colidem no `types/api.ts` gerado. O frontend usa tipos escritos à mão nessas telas. Vale corrigir na revisão.
- **Login de funcionário desligado** continua aceito (a pessoa pode ter outras empresas). A sessão entra sem empresa ativa e não acessa os dados desta empresa. Registrado como decisão a confirmar, sem impacto nos critérios.
- **Campos de data nativos** mostram o formato do navegador (o Chromium headless do teste usou mês/dia/ano). Não é defeito do app.
