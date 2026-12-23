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

- [ ] PatternAssignmentDialog.test: atribuir com ajuste; prévia mostra aviso de 9 dias seguidos; erro de data no passado
- [ ] HolidayBalanceCard.test: saldo e histórico; gestor não vê o botão de saldo inicial

## Critérios de pronto

- [ ] RF-06, RF-07, RF-31 e RF-32 atendidos na tela
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Usa `utils/violationMessages` criado na tarefa 21.
