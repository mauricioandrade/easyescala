# Techspec: Cadastros de estrutura e pessoas

| Campo | Valor |
|---|---|
| PRD | `tasks/prd-cadastros-estrutura-pessoas/prd.md` |
| Status | Aprovada |
| Data | 2026-12-21 |

## 1. Resumo técnico

O módulo `workforce` nasce nesta entrega (funcionário, vínculos e histórico de setor), em camadas como os demais. O `company` ganha o CRUD e o arquivamento de unidades e setores e o `LaborPolicyProvider` (limite semanal da lei com vigência, numa tabela global). O `identity` ganha o escopo do gestor (`manager_scopes`) e os convites de gestor e de funcionário, reaproveitando o fluxo de convite da Fundação. O `AccessScope` passa a carregar os setores do gestor, e todo acesso a funcionário é filtrado por ele (404 fora do escopo), com RLS nas tabelas novas. O estado do funcionário (ativo, admissão futura, desligado) é sempre derivado das datas. Um job diário só sincroniza o acesso ao app nas viradas de desligamento e readmissão. A contagem de ativos do `billing` passa a vir do `workforce`.

## 2. Análise do código atual

- **Módulos afetados:**
  - `shared`: `tenant/AccessScope` (setores do gestor), novo `cpf/` (validador e máscara, como `cnpj/`).
  - `company`: `data/Establishment`, `data/Department` e os repositórios ganham campos e regras; `CompanyService` só cria. Nasce `web/v1` neste módulo.
  - `identity`: `RequestIdentityResolver` (monta o escopo do gestor), `InvitationGuard` (hoje recusa todo papel diferente de `COMPANY_ADMIN`), `InvitationService`, `InvitationTransactions` (aceite), `MemberService`, `web/SecurityConfig` (regras por rota), `web/v1/*Invitation*`, `MemberV1`.
  - `billing`: `service/NoEmployeesYetCounter` sai; `GET /api/v1/subscription` ganha a contagem e passa a aceitar `MANAGER`.
  - `workforce`: novo.
  - Frontend: `AppNav`, `AppRoutes`, `RequireCompanyAdmin`, `TrialBanner`, `components/admin/InviteDialog`, `invitationColumns`, `services/invitationService`, `memberService`, `subscriptionService`.
- **Código parecido para seguir como referência:**
  - Service com auditoria e guarda: `identity/InvitationService.java`, `identity/service/MemberService.java`.
  - Porta implementada por outro módulo: `billing/ActiveEmployeeCounter.java`.
  - Validador de documento: `shared/cnpj/CnpjValidator.java` + `ValidCnpj`.
  - `ETag`/`If-Match`: `platform/web/v1/PlatformSubscriptionControllerV1.java` + `SubscriptionEntityTag`.
  - IT de isolamento: `identity/invitation/InvitationIsolationIT.java`, `identity/member/MemberIsolationIT.java`, `company/RlsIT.java`.
  - Job diário idempotente: `billing/service/TrialLifecycleJob.java`, `TrialCompanyProcessor`.
  - Frontend: `views` e `components/admin/*` (lista + diálogo de convite), `DataTable`, `QueryState`, `ConfirmDialog`, `TextField`, `SelectField`.
- **Padrões do projeto que se aplicam:** `AGENTS.md`, `.agents/rules/` (`domain` §2, §3 e §7, `api` §7, `java`, `folder-structure`, `tests`, `code-standards`, `javascript-typescript`, `tests-frontend`) e a skill `react-frontend`.

## 3. Arquitetura

### Módulos e dependências

```mermaid
graph LR
  platform --> company
  platform --> billing
  platform --> identity
  identity --> company
  identity --> notification
  billing --> identity
  billing --> notification
  workforce --> company
  workforce --> identity
  workforce --> billing
```

- `workforce` implementa duas portas de outros módulos: `billing.ActiveEmployeeCounter` (contagem de ativos) e `company.DepartmentUsage` (funcionários que impedem arquivar um setor). As portas evitam os ciclos `billing ↔ workforce` e `company ↔ workforce`.
- `identity` não conhece `workforce`. O aceite de um convite de funcionário publica `EmployeeInvitationAccepted`, que o `workforce` ouve **na mesma transação** (`@EventListener` síncrono) para ligar o cadastro ao usuário.
- O arquivamento de setor publica `DepartmentArchived` (company). O `identity` ouve na mesma transação e remove o setor dos escopos de gestor e dos convites pendentes de gestor.
- `ModularityTest` continua verificando que não há ciclos.

| Módulo | Responsabilidade nova |
|---|---|
| `company` | CRUD e arquivamento de unidade e setor; `DepartmentDirectory` (setores ativos, nomes, a que unidade pertencem) para os outros módulos; `LaborPolicyProvider` |
| `identity` | `manager_scopes`; convites `MANAGER` (com setores) e `EMPLOYEE` (com o funcionário); `EmployeeAccess` (desativar e reativar o acesso de funcionário, chamado pelo `workforce`) |
| `workforce` | funcionário, vínculos (admissão/desligamento), histórico de setor, limite do plano, aviso de jornada, convite de funcionário, `GET /me/employee`, job de acesso |
| `billing` | só troca a implementação da contagem e expõe a contagem na assinatura |

### Escopo de acesso

O `RequestIdentityResolver` já relê a membership a cada requisição. Agora ele também lê os setores do gestor e monta:

```java
public record AccessScope(UUID userId, UUID companyId, Role role, Set<UUID> departmentIds) {
    public boolean allDepartments() { return role == Role.COMPANY_ADMIN; }
    public boolean canAccessDepartment(UUID departmentId) { return allDepartments() || departmentIds.contains(departmentId); }
}
```

- `COMPANY_ADMIN`: todos os setores (sem listar ids).
- `MANAGER`: os ids de `manager_scopes` (só setores ativos, já que arquivar remove o escopo). Uma mudança de escopo vale na próxima requisição (RF-24).
- `EMPLOYEE`: nenhum setor; só alcança `/api/v1/me/**`, que busca o funcionário por `user_id`.

### Setor atual e setor pendente do funcionário

O histórico de setor (`department_assignments`) é a fonte da verdade:
- **setor atual** = a última atribuição com `start_date ≤ hoje`; se não houver (admissão futura), a primeira atribuição;
- **setor pendente** = atribuição com `start_date > hoje` posterior à atual (transferência futura). Só uma por vez.

Regras de acesso do gestor (RF-26 e a decisão de 21/12/2026 sobre transferência futura):
- **leitura**: setor atual **ou** pendente no escopo;
- **escrita** (editar, transferir, desligar, readmitir, convidar): setor atual no escopo. O gestor do setor de destino vê o funcionário como somente leitura (`readOnly: true` na resposta) até a data de início.

### Estado do funcionário (derivado, sem job)

Com `employments` (vínculos) e o `Clock` em `America/Sao_Paulo`:

| Estado | Condição sobre o último vínculo |
|---|---|
| `ACTIVE` | `admission_date ≤ hoje` e (`dismissal_date` nulo ou `≥ hoje`) |
| `FUTURE_ADMISSION` | `admission_date > hoje` |
| `DISMISSED` | `dismissal_date < hoje` |

O desligamento com data D vale até o fim de D: no dia D+1 o funcionário deixa de contar como ativo. A contagem de ativos numa data `d` é o número de funcionários com vínculo que cobre `d`.

### Acesso ao app nas viradas (job diário)

O estado é derivado, mas a membership `EMPLOYEE` e as sessões são do `identity` e precisam mudar de fato:
- **Na hora:** desligamento registrado com data já passada desativa o acesso na mesma transação. Readmissão com admissão hoje ou antes reativa o acesso.
- **Job `EmploymentAccessJob`**, todo dia às 00:05 (`America/Sao_Paulo`). Olha os vínculos com `dismissal_date` entre hoje−7 e ontem e chama `EmployeeAccess.revoke(companyId, userId)`, que desativa a membership `EMPLOYEE`, encerra as sessões e cancela convites pendentes. Também olha as readmissões com `admission_date` entre hoje−7 e hoje e chama `EmployeeAccess.restore(...)`. As duas operações são idempotentes, e a janela de 7 dias cobre dias em que o job não rodou.
- Só memberships `EMPLOYEE` são desativadas. Se a pessoa também é admin ou gestor, o acesso de gestão fica, e a tela avisa o admin.

### Limite do plano (RF-19)

Ao cadastrar ou readmitir com admissão em A (e ao mover uma data de admissão para antes), o `workforce`:
1. trava a linha da assinatura (`billing.SubscriptionService.lockEmployeeLimit(companyId)`, `SELECT ... FOR UPDATE`) e recebe `maxActiveEmployees`. Isso serializa dois cadastros simultâneos na mesma empresa;
2. calcula o **pico** de ativos a partir de A: a contagem em A e em cada data de admissão futura já cadastrada depois de A, já descontados os desligamentos;
3. recusa com `422 employee-limit-reached` se o pico + 1 passar do limite.

Isso cumpre o critério do PRD ("contando as admissões futuras") e também impede que uma admissão futura posterior estoure o limite.

### Aviso de jornada contratual (RF-09)

- `company.LaborPolicyProvider.forDate(LocalDate)` devolve a regra vigente na data (`weeklyHoursLimit`, `legalSource`).
- A data de referência é a admissão, quando futura, ou hoje.
- O `workforce` monta `warnings[]` na resposta de criar, editar e consultar. O aviso é recalculado a cada leitura e **nunca é salvo** (domain §4). Severidade `LEGAL_WARNING`, código `CONTRACT_ABOVE_WEEKLY_LIMIT`.
- A convenção coletiva ainda não existe. Quando vier, o aviso passa a usar o `EffectiveRulesResolver`, e o contrato da resposta não muda.

### Convites

| Papel | Quem convida | Rota | Dados extras | No aceite |
|---|---|---|---|---|
| `COMPANY_ADMIN` | admin | `POST /api/v1/invitations` | — | cria a membership (como hoje) |
| `MANAGER` | admin | `POST /api/v1/invitations` | `departmentIds` (≥1, setores ativos) | cria a membership `MANAGER` e as linhas de `manager_scopes` |
| `EMPLOYEE` | admin ou gestor do setor atual | `POST /api/v1/employees/{id}/invitation` | `employee_id` | cria a membership `EMPLOYEE` **ou**, se a pessoa já é admin/gestor da empresa, não cria nada; em ambos os casos publica `EmployeeInvitationAccepted` → `workforce` grava `employees.user_id` |

- O `InvitationGuard` passa a aceitar `MANAGER` e `EMPLOYEE`. `already-member` continua valendo para `COMPANY_ADMIN` e `MANAGER` (RF-25). Para `EMPLOYEE`, a recusa só acontece se o usuário já estiver ligado a outro funcionário da empresa.
- Funcionário com admissão futura pode ser convidado e entrar (decisão de 21/12/2026). Desligado, não.
- Trocar o e-mail do funcionário revoga o convite pendente (RF-29). Desligamento efetivo também revoga.
- Readmissão de quem já tinha acesso: a membership `EMPLOYEE` volta a ficar ativa na data de admissão, na hora ou pelo job (decisão de 21/12/2026), sem convite novo.

## 4. Modelo de dados

Migrations novas (sigo a numeração; **não** serão aplicadas por mim no banco local). Todas as tabelas com `company_id` têm RLS habilitado e forçado, com a política padrão `rls_bypassed() OR company_id = current_company_id()`.

| Migration | Tabela | Mudança / campos | Restrições / índices | RLS |
|---|---|---|---|---|
| V7 | `establishments` | + `state varchar(2) not null` (preenchido com a UF da empresa nas linhas existentes), + `city varchar(120) not null` (idem), + `archived_at timestamptz null`, + `archived_by uuid null`, + `version bigint not null default 0` | `unique(company_id, lower(name))` | já tem |
| V7 | `departments` | + `archived_at`, `archived_by`, `version` | `unique(establishment_id, lower(name))` | já tem |
| V7 | `labor_policies` | `id uuid`, `valid_from date not null`, `valid_to date null`, `weekly_hours_limit numeric(4,1) not null`, `legal_source varchar(200) not null` | `unique(valid_from)`; check `valid_to ≥ valid_from`; a não sobreposição é garantida pelos dados da migration e por `LaborPolicyProviderIT` | não (global, só leitura para o app) |
| V7 | (dados) | 44 h de 1988-10-05 a 2026-12-15 (CF/88 art. 7º XIII); 42 h de 2026-12-16 a 2027-12-15 (EC 141/2026); 40 h a partir de 2027-12-16 (EC 141/2026) | — | — |
| V8 | `manager_scopes` | `company_id`, `membership_id`, `department_id`, `created_at`, `created_by` | `pk(membership_id, department_id)`; FK memberships, departments; índice `(department_id)` | sim |
| V8 | `invitations` | + `employee_id uuid null` (só para `EMPLOYEE`; sem FK para não acoplar a `workforce`) | `unique(company_id, employee_id) where status = 'PENDING'` | já tem |
| V8 | `invitations` | + `department_ids uuid[] not null default '{}'` (setores do convite de gestor; substitui a tabela `invitation_departments` prevista antes, ver nota da tarefa 4) | — | já tem |
| V9 | `employees` | `id`, `company_id`, `name varchar(150)`, `cpf varchar(11)` (check só dígitos), `email varchar(254) null`, `job_title varchar(100)`, `weekly_contract_minutes int` (check > 0 e ≤ 10080), `unhealthy bool`, `hypersufficient bool`, `user_id uuid null` (FK users), `created_at`, `updated_at`, `version` | `unique(company_id, cpf)`; `unique(company_id, user_id) where user_id is not null`; índice `(company_id, lower(name))`; índice `(company_id, lower(email))` | sim |
| V9 | `employments` | `id`, `company_id`, `employee_id`, `admission_date date`, `dismissal_date date null`, `admitted_by`, `admitted_at`, `dismissed_by null`, `dismissed_at null` | check `dismissal_date ≥ admission_date`; no máximo um vínculo aberto por funcionário (`unique(employee_id) where dismissal_date is null`); a não sobreposição é checada no serviço, com o funcionário travado; índices `(company_id, admission_date)`, `(company_id, dismissal_date)` | sim |
| V9 | `department_assignments` | `id`, `company_id`, `employee_id`, `department_id`, `start_date date`, `created_by`, `created_at`, `cancelled_at null`, `cancelled_by null` | índice `(employee_id, start_date)` (só não canceladas); índice `(company_id, department_id)` | sim |

Decisões do modelo:
- **Jornada em minutos** (`weekly_contract_minutes`), exposta na API como `weeklyContractHours` decimal (ex.: 42.5). O limite superior de 10.080 minutos (168 h, as horas de uma semana) é físico, não legal. O legal só gera aviso.
- **CPF** guardado só com os dígitos, porque a busca por CPF precisa do valor. Sai mascarado (`***.456.789-**`) em listas e nunca vai para o log. Completo só no detalhe.
- **E-mail único entre os não desligados**: checado no serviço, dentro da transação que já trava a assinatura (criar e readmitir) ou com `SELECT ... FOR UPDATE` no funcionário (editar). Um índice parcial não resolve, porque "desligado" depende da data.
- **Transferência e desligamento cancelados** ficam na tabela (`cancelled_at`), para o histórico (RF-13, RF-17).
- **Unidade arquivada** arquiva junto os seus setores, publicando `DepartmentArchived` para cada um. Reativar a unidade não reativa os setores: cada setor é reativado à parte.
- Nada é apagado: não há `DELETE` em nenhuma tabela desta entrega.

## 5. Contratos de API

Convenções de `api.md` §7: tenant da sessão, 404 fora do escopo, Problem Details, paginação `page/size/sort` (máx. 100), CSRF em toda rota mutável, DTOs com sufixo `V1`. `Employee` tem `@Version`: o `GET` devolve `ETag`; `PUT` e os comandos (transferir, desligar, readmitir) exigem `If-Match` (`412` desatualizado, `428` ausente).

### Estrutura (`company`)

| Método | Rota | Entrada | Saída (sucesso) | Erros |
|---|---|---|---|---|
| GET | `/api/v1/establishments?status=ACTIVE\|ARCHIVED` | paginação | `200 Page<EstablishmentV1 { id, name, state, city, archived, departments[{ id, name, archived }] }>` | — |
| POST | `/api/v1/establishments` | `{ name, state, city }` | `201 EstablishmentV1` | `400`, `409 establishment-name-taken` |
| PUT | `/api/v1/establishments/{id}` | `{ name, state, city }` | `200 EstablishmentV1` | `400`, `404`, `409 establishment-name-taken` |
| POST | `/api/v1/establishments/{id}/archive` | — | `200 EstablishmentV1` | `404`, `422 establishment-has-active-employees` (com a contagem), `422 last-active-establishment` |
| POST | `/api/v1/establishments/{id}/reactivate` | — | `200 EstablishmentV1` | `404` |
| GET | `/api/v1/departments` | — | `200 [DepartmentOptionV1 { id, name, establishmentId, establishmentName }]`: só ativos e, para o gestor, só os do escopo | — |
| POST | `/api/v1/departments` | `{ establishmentId, name }` | `201 DepartmentV1` | `400`, `404`, `409 department-name-taken`, `422 establishment-archived` |
| PUT | `/api/v1/departments/{id}` | `{ name }` | `200 DepartmentV1` | `400`, `404`, `409 department-name-taken` |
| POST | `/api/v1/departments/{id}/archive` | — | `200 DepartmentV1` | `404`, `422 department-has-active-employees`, `422 last-active-department` |
| POST | `/api/v1/departments/{id}/reactivate` | — | `200 DepartmentV1` | `404`, `422 establishment-archived` |

Escrita em estrutura: só `COMPANY_ADMIN`. `GET /departments`: admin e gestor.

### Funcionários (`workforce`, `COMPANY_ADMIN` e `MANAGER`)

| Método | Rota | Entrada | Saída (sucesso) | Erros |
|---|---|---|---|---|
| GET | `/api/v1/employees?q=&establishmentId=&departmentId=&status=CURRENT\|DISMISSED` | paginação; `q` busca nome (sem diferenciar maiúsculas) ou dígitos do CPF; `CURRENT` (padrão) = ativos + admissão futura | `200 Page<EmployeeSummaryV1 { id, name, maskedCpf, jobTitle, department{id,name}, establishment{id,name}, status, scheduledDismissalDate?, appAccess }>` | — |
| POST | `/api/v1/employees` | `{ name, cpf, email?, jobTitle, admissionDate, departmentId, weeklyContractHours, unhealthy, hypersufficient, sendInvitation? }` | `201 EmployeeDetailV1` + `ETag` + `Location` | `400` (inclui `invalid-cpf`), `404` (setor fora do escopo ou arquivado), `409 cpf-already-registered`, `409 cpf-belongs-to-dismissed-employee` (com `employeeId` só se estiver no escopo de quem chama; fora dele vira `cpf-already-registered`), `409 email-in-use`, `422 employee-limit-reached` |
| GET | `/api/v1/employees/{id}` | — | `200 EmployeeDetailV1 { id, name, cpf, email, jobTitle, weeklyContractHours, unhealthy, hypersufficient, status, admissionDate, scheduledDismissalDate?, department, establishment, pendingTransfer?{ id, department, startDate }, appAccess (NONE\|INVITED\|ACTIVE\|INACTIVE), readOnly, history{ assignments[], employments[] }, warnings[{ code, severity, message, legalSource }] }` + `ETag` | `404` |
| PUT | `/api/v1/employees/{id}` | `If-Match`; `{ name, cpf, email?, jobTitle, admissionDate, weeklyContractHours, unhealthy, hypersufficient }` (data de admissão do vínculo atual) | `200 EmployeeDetailV1` + `ETag` | `400`, `404`, `409 cpf-already-registered`, `409 email-in-use`, `412`, `422 employee-limit-reached` (admissão movida para antes), `422 invalid-admission-date`, `428` |
| POST | `/api/v1/employees/{id}/transfers` | `If-Match`; `{ departmentId, startDate }` | `201 EmployeeDetailV1` + `ETag` | `400`, `404` (setor de destino fora do escopo), `412`, `422 transfer-date-in-past`, `422 transfer-pending`, `422 same-department`, `422 employee-dismissed`, `428` |
| DELETE | `/api/v1/employees/{id}/transfers/pending` | `If-Match` | `200 EmployeeDetailV1` | `404`, `412`, `428` |
| POST | `/api/v1/employees/{id}/dismissal` | `If-Match`; `{ dismissalDate }` | `200 EmployeeDetailV1` | `400`, `404`, `412`, `422 dismissal-before-admission`, `422 already-dismissed`, `428` |
| DELETE | `/api/v1/employees/{id}/dismissal` | `If-Match` | `200 EmployeeDetailV1` | `404`, `412`, `422 dismissal-already-effective`, `428` |
| POST | `/api/v1/employees/{id}/readmission` | `If-Match`; `{ admissionDate, departmentId }` | `200 EmployeeDetailV1` | `400`, `404`, `412`, `422 employee-not-dismissed`, `422 admission-before-last-dismissal`, `422 employee-limit-reached`, `428` |
| POST | `/api/v1/employees/{id}/invitation` | — (cria ou, se pendente, reenvia) | `200 EmployeeDetailV1` | `404`, `422 employee-without-email`, `422 employee-dismissed`, `409 already-linked` |
| DELETE | `/api/v1/employees/{id}/invitation` | — | `204` | `404`, `422 invitation-not-pending` |
| GET | `/api/v1/employees/job-titles?q=` | — | `200 [string]` (até 20 cargos já usados na empresa) | — |

O gestor do setor de destino de uma transferência futura recebe `readOnly: true`. Nas rotas de escrita, esse gestor recebe `404`.

### Próprio funcionário (`workforce`, qualquer papel da empresa)

| Método | Rota | Entrada | Saída (sucesso) | Erros |
|---|---|---|---|---|
| GET | `/api/v1/me/employee` | — | `200 MyEmployeeV1 { name, jobTitle, department, establishment, status }` | `404` (usuário sem cadastro de funcionário nesta empresa) |

### Gestores e convites (`identity`, `COMPANY_ADMIN`)

| Método | Rota | Entrada | Saída (sucesso) | Erros |
|---|---|---|---|---|
| GET | `/api/v1/members?role=MANAGER&status=` | paginação | `200 Page<MemberV1 { ..., departments[{ id, name }] }>` (`departments` vazio para admin) | — |
| PUT | `/api/v1/members/{id}/departments` | `{ departmentIds[] }` (≥1) | `200 MemberV1` | `400`, `404` (membro ou setor), `422 not-a-manager` |
| POST | `/api/v1/invitations` | `{ name, email, role: COMPANY_ADMIN\|MANAGER, departmentIds? }` (obrigatório e ≥1 para `MANAGER`) | `201 InvitationV1 { ..., departments[] }` | `400`, `404` (setor), `409 invitation-pending`, `409 already-member`, `422 role-not-allowed` (`EMPLOYEE` só pela rota do funcionário) |
| GET | `/api/v1/invitations?status=&role=` | paginação | `200 Page<InvitationV1>` | — |

### Assinatura (`billing`)

| Método | Rota | Mudança |
|---|---|---|
| GET | `/api/v1/subscription` | + `activeEmployees`, + `nearEmployeeLimit` (≥ 90%); passa a aceitar `MANAGER` |

`GET /api/v1/platform/companies` passa a mostrar a contagem real automaticamente (RF-22).

## 6. Frontend

- **Telas novas (`views/`):**
  - `StructureView` (`/estrutura`, admin): unidades com os seus setores, filtro ativos/arquivados, criar/editar/arquivar/reativar.
  - `EmployeeListView` (`/funcionarios`): busca, filtros (unidade, setor, situação), tabela paginada com CPF mascarado, situação e acesso ao app.
  - `EmployeeCreateView` (`/funcionarios/novo`): formulário. Com 1 setor só, o setor já vem escolhido (PRD §9).
  - `EmployeeDetailView` (`/funcionarios/:id`): dados, avisos, histórico de setores e vínculos, acesso ao app e ações. Em `readOnly`, sem ações.
  - `EmployeeEditView` (`/funcionarios/:id/editar`).
  - `ManagersView` (`/gestores`, admin): gestores com setores, convites de gestor, editar setores, desativar/reativar.
  - `MyEmployeeView` (`/meus-dados`): dados do funcionário só para leitura + "sua escala ainda não foi publicada". É a tela inicial do `EMPLOYEE`. Para gestor e admin, aparece no menu se `GET /me/employee` responder 200 (RF-31).
- **Componentes novos:**
  - em `components/structure/`: `EstablishmentCard`, `EstablishmentDialog`, `DepartmentDialog`;
  - em `components/employee/`: `EmployeeForm`, `CpfField` (máscara visual com `inputMode="numeric"`, valor sem máscara, rótulo e descrição para leitor de tela), `JobTitleField` (sugestões com `datalist`), `EmployeeFilterBar`, `employeeColumns`, `EmployeeStatusBadge`, `EmployeeWarnings`, `EmployeeHistory`, `AppAccessCard`, `TransferDialog`, `DismissalDialog`, `ReadmissionDialog`;
  - em `components/manager/`: `ManagerInviteDialog`, `ManagerDepartmentsDialog`, `DepartmentCheckboxList` (checkboxes nativos, sem dependência nova), `managerColumns`;
  - `EmployeeLimitIndicator` ("N de M funcionários", com aviso a partir de 90%), no `AppHeader` para admin e gestor.
- **Componentes alterados:**
  - `AppNav`: menu por papel. Admin: Estrutura, Funcionários, Gestores, Administradores. Gestor: Funcionários. Funcionário: Meus dados.
  - `AppRoutes` e redirecionamento da tela inicial por papel.
  - `RequireCompanyAdmin` vira `RequireRole roles=[...]`.
  - `InviteDialog`/`invitationColumns`: a tela de administradores filtra `role=COMPANY_ADMIN`.
- **Estados:** toda lista e tela com carregando, vazio, erro e sucesso, por exemplo:
  - funcionários vazio: "cadastrar o primeiro funcionário";
  - gestor sem setor: "você ainda não tem setores atribuídos, fale com o administrador";
  - `me/employee` sem cadastro (404): "você ainda não está ligado a um cadastro de funcionário";
  - `412` (alguém editou antes): mensagem pedindo para recarregar.
- **Services:** `establishmentService`, `departmentService`, `employeeService`, `meService`; alterados: `invitationService` (papel e setores), `memberService` (setores), `subscriptionService` (contagem).
- **Hooks:** `useEstablishments`, `useEstablishmentActions`, `useDepartmentOptions`, `useEmployees`, `useEmployeeFilters`, `useEmployee`, `useEmployeeForm`, `useCreateEmployee`, `useUpdateEmployee`, `useTransferEmployee`, `useDismissEmployee`, `useReadmitEmployee`, `useEmployeeInvitation`, `useJobTitles`, `useManagers`, `useManagerDepartments`, `useMyEmployee`.
- **Validação:** o Zod espelha só o formato (obrigatórios, e-mail, CPF com 11 dígitos, número positivo). O dígito do CPF, a duplicidade, o limite do plano e o aviso legal vêm sempre do backend.
- **ETag:** o `apiClient` ganha suporte para ler o `ETag` e enviar `If-Match`, seguindo o que a tela da assinatura do platform admin já faz.

## 7. Decisões técnicas

| Decisão | Por quê | Alternativa descartada |
|---|---|---|
| Estado do funcionário derivado das datas, sem campo de status | A contagem nunca fica velha nem depende do job ter rodado (domain §7: contagem sempre derivada) | Campo `status` atualizado por job |
| Job diário só para o acesso ao app (membership e sessões) nas viradas, com janela de 7 dias e operações idempotentes | A membership e as sessões são estado do `identity` e precisam mudar de fato; a janela cobre dias sem execução | Checar o vínculo a cada requisição no `ActiveMembershipFilter` (criaria `identity → workforce`, um ciclo) |
| Histórico de setor em `department_assignments` com `start_date`, sem `department_id` no funcionário | Transferência futura, leitura pelo destino e histórico saem da mesma tabela, sem duplicar dado | `employees.department_id` + tabela de histórico (duas fontes que podem divergir) |
| `manager_scopes` no `identity`, ligado à membership | O escopo é de acesso, como a membership, e é lido junto com ela a cada requisição | `workforce` guardar o escopo (o `identity` precisaria dele para montar o `AccessScope`) |
| Portas `ActiveEmployeeCounter` (billing) e `DepartmentUsage` (company) implementadas pelo `workforce` | Mantém o grafo sem ciclos, como já foi feito com o contador na Fundação | `billing`/`company` dependerem de `workforce` |
| `EmployeeInvitationAccepted` e `DepartmentArchived` com `@EventListener` síncrono (mesma transação) | Ligar o cadastro ao usuário e limpar escopos precisa ser tudo ou nada com o aceite ou o arquivamento | `@ApplicationModuleListener` assíncrono depois do commit (janela com dado inconsistente) |
| Limite do plano com trava na linha da assinatura (`FOR UPDATE`) e checagem do pico a partir da admissão | Dois cadastros simultâneos no último lugar não passam; admissões futuras não estouram o limite depois | Contagem sem trava; checar só a data da admissão |
| `LaborPolicyProvider` no `company`, sobre a tabela global `labor_policies` carregada por migration (decisão de 21/12/2026) | Limite com vigência como dado, nunca constante (domain §3); fica perto da convenção coletiva; `workforce` e o futuro `scheduling` dependem de `company` sem ciclo. Mudança de lei = migration nova | Módulo `scheduling` agora (ciclo com `workforce`); valor em `application.yml` |
| Aviso de jornada calculado na resposta (`warnings[]`), nunca salvo | Mesmo princípio das violações (domain §4); muda sozinho quando a regra muda | Guardar o aviso no cadastro |
| Uma membership por usuário e empresa; o vínculo gestor+funcionário é `employees.user_id` | Respeita `unique(company_id, user_id)` da Fundação; o papel de gestão e o cadastro de funcionário são coisas diferentes | Duas memberships por usuário na empresa |
| Comandos (transferir, desligar, readmitir) como `POST` em sub-recursos com `If-Match` | Cada comando tem regra e histórico próprios; o `If-Match` evita que dois gestores mexam no mesmo funcionário ao mesmo tempo | Um `PATCH` genérico com o status |
| Unidade e setor sem `ETag` (só `@Version` + `409` em conflito) | Edição rara e de poucos campos; `api.md` exige `ETag` só nos agregados editáveis de escala, convenção e funcionário | `If-Match` também aqui |
| CPF guardado só com os dígitos, mascarado nas listas | A busca por CPF precisa do valor; a máscara e o log limpo atendem à LGPD | Hash do CPF (impede a busca parcial e a exibição no detalhe) |

## 8. Segurança e privacidade

- **Autorização por rota (`SecurityConfig`):**
  - escrita em `/api/v1/establishments/**` e `/api/v1/departments/**`: `COMPANY_ADMIN`;
  - `GET /api/v1/departments` e `/api/v1/employees/**`: `COMPANY_ADMIN` e `MANAGER`;
  - `/api/v1/me/**`: todos os papéis da empresa;
  - `GET /api/v1/subscription`: `COMPANY_ADMIN` e `MANAGER`;
  - `/api/v1/members/**` e `/api/v1/invitations/**`: `COMPANY_ADMIN` (como hoje).
- **Escopo:** todo repositório de `workforce` recebe o `AccessScope` e filtra por `company_id` e pelo setor atual/pendente. `departmentId` e `employeeId` vindos da requisição sempre são checados contra o escopo. Fora dele: `404`. O `409 cpf-belongs-to-dismissed-employee` só revela o id quando o funcionário está no escopo.
- **RLS** nas tabelas novas (`manager_scopes`, `invitation_departments`, `employees`, `employments`, `department_assignments`). `labor_policies` é global, com `SELECT` apenas para o `easyescala_app`.
- **LGPD:** CPF mascarado em listas e nunca em log, nem em mensagem de erro ou payload de auditoria (a auditoria grava o id do funcionário). E-mail mascarado no log, como já é feito. Nenhum dado do funcionário nos eventos além de ids.
- **Entrada:** Bean Validation em todos os DTOs: CPF (`@ValidCpf`), e-mail, tamanhos, UF com 2 letras, `weeklyContractHours > 0` e ≤ 168, datas obrigatórias, `departmentIds` não vazio para gestor.
- **Somente leitura:** o `SubscriptionWriteGuardFilter` já cobre todas as rotas novas (RF-32), sem mudança.
- **Auditoria (`AuditLog`):** `establishment.*`, `department.*` (criado, alterado, arquivado, reativado), `employee.created/updated/transferred/transfer-cancelled/dismissed/dismissal-cancelled/readmitted`, `manager.scope-changed` (de/para), `employee-access.revoked/restored` e os eventos de convite que já existem.

## 9. Estratégia de testes

| Nível | O que cobrir | Ferramenta |
|---|---|---|
| Unitário | `CpfValidator` e máscara; estado do funcionário (ativo, admissão futura, desligado) com `Clock.fixed` nas viradas de dia; setor atual/pendente; cálculo do pico do limite (admissões futuras, desligamentos, empate no limite); aviso de jornada (42 h hoje, 40 h com admissão depois de 2027-12-16, sem aviso no limite exato); `AccessScope.canAccessDepartment` | JUnit 5, AssertJ |
| Integração | Cada endpoint da seção 5 com caminho feliz e erros; `labor_policies` (provider por data nas fronteiras 2026-12-15/16 e 2027-12-15/16); convite de gestor e de funcionário ponta a ponta (conta nova, conta existente, gestor que vira funcionário); arquivar setor remove o escopo; `EmploymentAccessJob` (desliga, readmite, idempotente, janela); concorrência do limite (duas criações simultâneas no último lugar, só uma passa); `412`/`428` | `@SpringBootTest` + MockMvc + Testcontainers (app como `easyescala_app`); `MutableClock` |
| Isolamento (obrigatório) | `EmployeeScopeIsolationIT`: gestor do setor A contra funcionário do setor B em **cada** rota de `/employees/**` → 404; gestor do destino com transferência futura: lê com `readOnly`, escrita → 404; gestor em estrutura, gestores, convites de admin → 404; funcionário em `/employees/**` → 404 (negação de papel responde 404, só CSRF responde 403); `TenantIsolation` (empresa A contra B) nas rotas novas; `RlsIT` estendido às tabelas novas | Testcontainers |
| Modularidade | `ModularityTest` com o novo `workforce` | Spring Modulith Test |
| Frontend | services com MSW; hooks; telas com os 4 estados; `EmployeeForm` (validação de formato, erro do servidor no campo, aviso de jornada exibido); `CpfField` (máscara e acessibilidade); menu e rotas por papel; `EmployeeLimitIndicator` (abaixo e acima de 90%) | Vitest, Testing Library, MSW |
| E2E | Admin cria unidade e setor → cadastra funcionário → convida gestor do setor (e-mail pelo Mailpit) → gestor entra e só vê os funcionários do setor dele → gestor convida o funcionário → funcionário entra e vê "Meus dados" com o aviso de escala não publicada | Playwright |

Cobertura mínima de 80% (JaCoCo e Vitest), como manda `tests.md`.

## 10. Dependências

Nenhuma. Tudo usa o que a Fundação já trouxe: Spring Data JPA, Flyway, Spring Modulith, `@Scheduled`, React Hook Form, Zod, TanStack Query e componentes shadcn já copiados. Checkbox e sugestão de cargo usam elementos nativos (`<input type="checkbox">`, `<datalist>`).

## 11. Riscos técnicos

| Risco | Impacto | Mitigação |
|---|---|---|
| Consulta de escopo (setor atual/pendente) lenta na lista de funcionários | Médio | Índices em `department_assignments(employee_id, start_date)` e `(company_id, department_id)`; subconsulta lateral para o setor atual; medir com 1.000 funcionários num IT |
| Job de acesso não roda num dia | Baixo | Janela de 7 dias + operações idempotentes; desligamento já vencido é aplicado na hora do registro |
| Esquecer o filtro de escopo numa rota nova | Alto | Repositórios exigem o `AccessScope` na assinatura; `EmployeeScopeIsolationIT` cobre cada rota (critério de pronto) |
| Evento síncrono falhar e desfazer o aceite do convite | Médio | É o comportamento desejado (tudo ou nada); IT cobre o caminho feliz e o erro |
| Sobreposição de vínculos sem constraint de banco (o dono das tabelas não é superusuário, então nada de `btree_gist`) | Baixo | Readmissão exige admissão depois do último desligamento, com o funcionário travado (`@Version` + `If-Match`); índice parcial impede dois vínculos abertos; testes unitários e de integração |
| Mudança de `AccessScope` quebra código da Fundação | Baixo | Campos atuais mantidos; só métodos novos; `AccessScopeTest` estendido |

## 12. Rastreabilidade

| Requisito do PRD | Onde é atendido |
|---|---|
| RF-01 | `POST/PUT /api/v1/establishments` → `company.service.EstablishmentService`; `StructureView`; `EstablishmentControllerIT` |
| RF-02 | `POST/PUT /api/v1/departments` → `DepartmentService`; `StructureView`; `DepartmentControllerIT` |
| RF-03 | índices `unique(company_id, lower(name))`, `unique(establishment_id, lower(name))` + `409 *-name-taken`; `EstablishmentControllerIT`, `DepartmentControllerIT` |
| RF-04 | `/archive`, `/reactivate`; porta `DepartmentUsage` (workforce); `422 *-has-active-employees`, `last-active-*`; `StructureArchiveIT` |
| RF-05 | `DepartmentArchived` → `identity` remove `manager_scopes` e `invitation_departments`; `ManagerScopeArchiveIT` |
| RF-06 | `POST /api/v1/employees` → `workforce.service.EmployeeService`; `EmployeeCreateView`; `EmployeeControllerIT` |
| RF-07 | `CpfValidator` + `unique(company_id, cpf)` + `409 cpf-*`; `CpfValidatorTest`, `EmployeeControllerIT` |
| RF-08 | checagem de e-mail entre não desligados no `EmployeeService`; `EmployeeControllerIT` |
| RF-09 | `company.LaborPolicyProvider` + `labor_policies` + `warnings[]`; `EmployeeWarnings`; `LaborPolicyProviderIT`, `ContractHoursWarningTest` |
| RF-10 | `GET /api/v1/employees` com busca e filtros; `EmployeeListView`; `EmployeeSearchIT` |
| RF-11 | `PUT /api/v1/employees/{id}` com `If-Match`; `EmployeeEditView`; `EmployeeControllerIT` |
| RF-12 | `POST /employees/{id}/transfers`; `department_assignments`; `TransferDialog`; `EmployeeTransferIT` |
| RF-13 | `DELETE /employees/{id}/transfers/pending`; `EmployeeTransferIT` |
| RF-14 | `history` no `EmployeeDetailV1`; `EmployeeHistory`; `EmployeeControllerIT` |
| RF-15 | `POST /employees/{id}/dismissal`; `employments`; `DismissalDialog`; `EmployeeDismissalIT` |
| RF-16 | `EmploymentAccessJob` + `identity.EmployeeAccess.revoke` (membership, sessões, convites); `EmploymentAccessJobIT` |
| RF-17 | `DELETE /employees/{id}/dismissal`; `EmployeeDismissalIT` |
| RF-18 | `POST /employees/{id}/readmission` + `EmployeeAccess.restore`; `ReadmissionDialog`; `EmployeeReadmissionIT` |
| RF-19 | `SubscriptionService.lockEmployeeLimit` + cálculo do pico; `422 employee-limit-reached`; `EmployeeLimitIT`, `EmployeeLimitPeakTest` |
| RF-20 | limite checado só em criar, readmitir e antecipar admissão; `EmployeeLimitIT` |
| RF-21 | `GET /api/v1/subscription` com `activeEmployees`/`nearEmployeeLimit`, aberto ao gestor; `EmployeeLimitIndicator`; `SubscriptionControllerIT` |
| RF-22 | `workforce` implementa `ActiveEmployeeCounter` (sai `NoEmployeesYetCounter`); `PlatformCompanyListIT` |
| RF-23 | `POST /api/v1/invitations` com `MANAGER` + `invitation_departments`; aceite cria `manager_scopes`; `ManagerInviteDialog`; `ManagerInvitationIT` |
| RF-24 | `GET /members?role=MANAGER`, `PUT /members/{id}/departments`, status e convites como hoje; `ManagersView`; `ManagerAdminIT` |
| RF-25 | `InvitationGuard` (`already-member` para admin/gestor); `ManagerInvitationIT` |
| RF-26 | `AccessScope.departmentIds` + repositórios do `workforce` por escopo; `EmployeeScopeIsolationIT` |
| RF-27 | `SecurityConfig` por papel + menu por papel; `EmployeeScopeIsolationIT`, testes do `AppNav` |
| RF-28 | `POST/DELETE /employees/{id}/invitation` → `identity.InvitationService.inviteEmployee`; `AppAccessCard`; `EmployeeInvitationIT` |
| RF-29 | `EmployeeService.update` revoga o convite pendente ao trocar o e-mail; `EmployeeInvitationIT` |
| RF-30 | `GET /api/v1/me/employee`; `MyEmployeeView`; `MyEmployeeIT` |
| RF-31 | `employees.user_id` + aceite sem nova membership para quem já é membro; menu "Meus dados"; `EmployeeInvitationIT` |
| RF-32 | `SubscriptionWriteGuardFilter` (sem mudança) cobrindo as rotas novas; `SubscriptionWriteGuardIT` estendido |

## 13. Fora do escopo técnico

- Importação por planilha, turnos, padrões, atribuição de padrão, feriados, convenção coletiva (`LaborAgreement`, `EffectiveRulesResolver`) e configurações da empresa.
- Cache do escopo do gestor (a membership e os setores são relidos a cada requisição; cache só se a medição mostrar necessidade).
- Busca sem acento (`unaccent`): exigiria extensão nova no banco; a busca ignora só maiúsculas/minúsculas.
- Lista de cargos cadastrada por empresa (o cargo é texto livre com sugestões).
- Edição do histórico de setores e vínculos no passado.
- Notificação ao funcionário ou gestor quando o escopo, a transferência ou o desligamento mudam (o PRD não pede; entra com as notificações de escala).
