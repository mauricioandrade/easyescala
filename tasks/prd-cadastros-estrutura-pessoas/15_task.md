# Tarefa 15: Frontend: lista, cadastro e edição de funcionário

| Campo | Valor |
|---|---|
| Depende de | 7, 12 |
| Paralelizável | sim (com 13 e 14) |
| Requisitos | RF-06, RF-07, RF-08, RF-09, RF-10, RF-11 |
| Techspec | seção 6 |

## Objetivo

Admin e gestor listam, buscam, cadastram e editam funcionários, com o aviso de jornada vindo do backend.

## Arquivos

- **Criar:**
  - frontend/src/views/EmployeeListView.tsx
  - frontend/src/views/EmployeeCreateView.tsx
  - frontend/src/views/EmployeeEditView.tsx
  - frontend/src/components/employee/EmployeeForm.tsx
  - frontend/src/components/employee/CpfField.tsx
  - frontend/src/components/employee/JobTitleField.tsx
  - frontend/src/components/employee/EmployeeFilterBar.tsx
  - frontend/src/components/employee/employeeColumns.tsx
  - frontend/src/components/employee/EmployeeStatusBadge.tsx
  - frontend/src/components/employee/EmployeeWarnings.tsx
  - frontend/src/services/employeeService.ts
  - frontend/src/hooks/ (useEmployees, useEmployeeFilters, useEmployeeForm, useCreateEmployee, useUpdateEmployee, useJobTitles)
  - frontend/src/testes ao lado de cada view e componente
- **Alterar:**
  - frontend/src/AppRoutes.tsx
  - frontend/src/test/mocks/
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Lista com busca, filtros (unidade, setor, situação), paginação, CPF mascarado, situação e acesso ao app.
3. Formulário: nome, CPF (`CpfField`: máscara visual, valor só com dígitos, acessível), e-mail opcional, cargo (`datalist` com `job-titles`), admissão, setor (pré-selecionado se só houver um), jornada em horas, insalubre, hipersuficiente, "enviar convite" (só com e-mail).
4. Erros do servidor no campo certo (`invalid-cpf`, `cpf-*`, `email-in-use`); `employee-limit-reached` como alerta; `cpf-belongs-to-dismissed-employee` com link para o funcionário.
5. Depois de salvar, ir para o detalhe; `warnings[]` exibidos (`EmployeeWarnings`), sem parecer consultoria jurídica.
6. Edição com `If-Match` e tratamento de 412.

## Testes

- [x] EmployeeListView: 4 estados, busca e filtros mudam a consulta
- [x] EmployeeForm: validação de formato; erro do servidor no campo; setor único pré-selecionado
- [x] CpfField: máscara, valor sem pontuação, leitor de tela
- [x] EmployeeWarnings: mensagem e fonte

## Critérios de pronto

- [x] RF-06 a RF-11 na tela
- [x] Comando de verificação passa: `cd frontend && npm test && npm run lint && npm run typecheck`
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Zod valida só formato; dígito do CPF, duplicidade, limite e aviso vêm do backend (AGENTS.md).

- Rotas: `/funcionarios`, `/funcionarios/novo`, `/funcionarios/:id/editar` e, **provisoriamente**, `/funcionarios/:id` também abre a edição (com os avisos do backend no topo). A tarefa 16 troca essa rota pelo `EmployeeDetailView`.
- Depois de salvar (cadastro ou edição) vai para `/funcionarios/:id`; os avisos (`warnings[]`) aparecem lá, recalculados pelo backend a cada leitura.
- `ApiError.properties` guarda o Problem Details inteiro, para ler `employeeId` de `cpf-belongs-to-dismissed-employee` (link para o funcionário desligado).
- `useEmployee(id)` (usado pela edição) já existe em `hooks/useEmployees.ts`; a tarefa 16 reaproveita.
- `SelectField` ganhou `error`; novo `CheckboxField`. "Enviar convite" fica desabilitado sem e-mail; o backend já recebe `sendInvitation`, que passa a valer na tarefa 11.
- Os filtros ficam na URL (`q`, `unidade`, `setor`, `situacao`, `pagina`). As opções de unidade e setor vêm de `GET /departments`, que já respeita o escopo do gestor.
- Funcionário `readOnly` (transferência pendente para o setor do gestor) mostra só o aviso, sem formulário.
- Após salvar, invalida `employees` e `subscription` (indicador de limite).
