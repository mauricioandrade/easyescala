# Tarefa 20: Frontend: padrão e saldo de feriados no detalhe do funcionário

| Campo | Valor |
|---|---|
| Depende de | 16, 21 |
| Paralelizável | sim (com 22) |
| Requisitos | RF-06, RF-07, RF-31, RF-32 |
| Techspec | seção 6 |

## Objetivo

No detalhe do funcionário, admin e gestor veem e trocam o padrão (com folgas fixas e prévia) e veem o saldo de feriados; o admin informa o saldo inicial.

## Arquivos

- **Criar:**
  - frontend/src/components/employee/ (PatternAssignmentCard, PatternAssignmentDialog, AssignmentPreview, HolidayBalanceCard, HolidayOpeningDialog)
  - frontend/src/services/ (patternAssignmentService, holidayBalanceService)
  - frontend/src/hooks/ (usePatternAssignment, useHolidayBalance)
  - frontend/src/components/employee/PatternAssignmentDialog.test.tsx
  - frontend/src/components/employee/HolidayBalanceCard.test.tsx
- **Alterar:**
  - frontend/src/components/employee/EmployeeDetailContent.tsx
  - frontend/src/test/mocks/handlers.ts
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Diálogo: padrão, âncora, início de vigência, ajustes por posição; prévia com os avisos (textos de `utils/violationMessages`, da tarefa 21).
3. Saldo: número, histórico curto; botão de saldo inicial só para admin.

## Testes

- [x] PatternAssignmentDialog.test: atribuir com ajuste; prévia mostra aviso de 9 dias seguidos; erro de data no passado
- [x] HolidayBalanceCard.test: saldo e histórico; gestor não vê o botão de saldo inicial

## Critérios de pronto

- [x] RF-06, RF-07, RF-31 e RF-32 atendidos na tela
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Usa `utils/violationMessages` criado na tarefa 21.
- Feito:
  - Cada dia do ciclo vira um campo com o turno do padrão; o que for diferente do padrão é enviado como ajuste. A prévia some quando o formulário muda, para não mostrar um resultado antigo.
  - `ViolationSections` (usada aqui e no painel da Escala) recebe só os nomes de turnos e funcionários.
  - Funcionário desligado ou em consulta pelo gestor não mostra os botões.
