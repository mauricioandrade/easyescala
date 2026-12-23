# Tarefa 22: Frontend: edição na grade (seleção, valores, café, regerar)

| Campo | Valor |
|---|---|
| Depende de | 14, 21 |
| Paralelizável | sim (com 20) |
| Requisitos | RF-11, RF-12, RF-29 |
| Techspec | seção 6 |

## Objetivo

Admin e gestor selecionam células por mouse ou teclado, aplicam turno, folga ou ausência, trocam o café e regeram funcionários.

## Arquivos

- **Criar:**
  - frontend/src/hooks/ (useGridSelection, useScheduleEdit)
  - frontend/src/components/schedule/ (CellPicker, BreakPicker, RegenerateDialog)
  - frontend/src/hooks/useGridSelection.test.ts
  - frontend/src/components/schedule/ScheduleGrid.edit.test.tsx
- **Alterar:**
  - frontend/src/components/schedule/ (ScheduleGrid, GridCell)
  - frontend/src/services/scheduleService.ts
  - frontend/src/test/mocks/handlers.ts
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. `useGridSelection`: setas movem (roving tabindex), Shift+setas estende, Enter abre o picker, Esc limpa; lógica pura.
3. `useScheduleEdit`: `PATCH` com `If-Match`, troca o cache pela grade devolvida; 422 `blocking-violation` mostra o motivo; 412 pede recarregar.
4. `RegenerateDialog`: escolher funcionários e confirmar que as edições se perdem.

## Testes

- [ ] useGridSelection.test: mover, estender, limpar
- [ ] ScheduleGrid.edit.test: aplicar folga em 3 células pelo teclado; turno em férias mostra o motivo; trocar café; regerar Ana

## Critérios de pronto

- [ ] RF-11, RF-12 e RF-29 atendidos na tela
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Padrão WAI-ARIA de grid. Sem arrastar e soltar.
