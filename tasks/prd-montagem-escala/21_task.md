# Tarefa 21: Frontend: tela Escala (gerar, grade, totais, cobertura e problemas)

| Campo | Valor |
|---|---|
| Depende de | 13 |
| Paralelizável | sim (com 14, 15, 16) |
| Requisitos | RF-10, RF-13, RF-15, RF-20, RF-36 |
| Techspec | seção 6 |

## Objetivo

Admin e gestor escolhem setor e mês, geram o rascunho e veem a grade somente leitura com totais, cobertura e o painel de problemas com os textos.

## Arquivos

- **Criar:**
  - frontend/src/views/ScheduleView.tsx
  - frontend/src/components/schedule/ (SchedulePicker, ScheduleGrid, GridRow, GridCell, TotalsCells, CoverageRow, ViolationPanel, ViolationMessage, PublishedBadge)
  - frontend/src/services/scheduleService.ts
  - frontend/src/hooks/useSchedule.ts
  - frontend/src/utils/violationMessages.ts (+ teste)
  - frontend/src/views/ScheduleView.test.tsx
- **Alterar:**
  - frontend/src/AppRoutes.tsx
  - frontend/src/views/lazyViews.ts
  - frontend/src/utils/navItems.ts
  - frontend/src/types/schedule.ts
  - frontend/src/test/mocks/handlers.ts
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Carregar a skill `react-frontend` (e `frontend-design` para a grade).
2. Rota `/escala` para admin e gestor; setor e mês na URL.
3. 404 `schedule-not-generated` → estado vazio com "Gerar rascunho".
4. Grade `role="grid"` com cabeçalho de dias (feriado e domingo destacados com ícone/texto, não só cor), coluna de nomes fixa, células travadas com motivo, totais por semana e mês, horas noturnas, linha de cobertura.
5. `violationMessages`: um texto por `RuleCode` a partir de `facts`, com a fonte e o aviso "não é parecer jurídico"; painel agrupado por severidade, conhecidos recolhidos, `aria-live="polite"`.

## Testes

- [ ] ScheduleView.test: gerar; grade com feriado; célula travada; painel com aviso grave e texto completo; escala publicada com selo; estados
- [ ] violationMessages.test: texto de interjornada com horas e fonte; todo código tem texto

## Critérios de pronto

- [ ] RF-13, RF-15 e RF-20 atendidos na tela
- [ ] Revisão com `web-design-guidelines` sem itens graves
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Os textos ficam só no frontend; o backend manda `code` + `facts`.
