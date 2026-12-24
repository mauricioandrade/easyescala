# Tarefa 23: Frontend: publicar, avisos conhecidos e fila do feriado

| Campo | Valor |
|---|---|
| Depende de | 15, 16, 22 |
| Paralelizável | não |
| Requisitos | RF-33, RF-34, RF-35 |
| Techspec | seção 6 |

## Objetivo

Admin e gestor publicam confirmando os avisos graves, marcam avisos como conhecidos e aplicam a fila de um feriado.

## Arquivos

- **Criar:**
  - frontend/src/components/schedule/ (PublishDialog, KnownWarningDialog, HolidayQueueDialog)
  - frontend/src/services/knownWarningService.ts
  - frontend/src/hooks/ (usePublishSchedule, useKnownWarnings, useHolidayQueue)
  - frontend/src/components/schedule/PublishDialog.test.tsx
  - frontend/src/components/schedule/HolidayQueueDialog.test.tsx
- **Alterar:**
  - frontend/src/views/ScheduleView.tsx
  - frontend/src/components/schedule/ViolationPanel.tsx
  - frontend/src/test/mocks/handlers.ts
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. `PublishDialog`: lista os avisos graves não conhecidos com "Publicar mesmo assim"; envia `acknowledged`; 409 com novos avisos atualiza a lista.
3. `KnownWarningDialog`: a partir de um aviso do painel, escolhe funcionários e motivo (mínimo 10 caracteres); desfazer no grupo de conhecidos.
4. `HolidayQueueDialog`: ordem e sugestão por turno; aplicar envia o `PATCH`.

## Testes

- [x] PublishDialog.test: confirmar e publicar; 409 atualiza a lista; sem avisos publica direto
- [x] KnownWarningDialog: motivo curto mostra erro
- [x] HolidayQueueDialog.test: aplicar a sugestão

## Critérios de pronto

- [x] RF-33 a RF-35 atendidos na tela
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Nenhuma.

- Feito:
  - **Publicar:** confirma os avisos graves que estão na tela. No `409`, junta os que o servidor encontrou, recarrega a grade e pede a confirmação de novo.
  - **Avisos conhecidos:** o botão aparece em cada aviso grave do rascunho; "Desfazer" fica no grupo recolhido, com o motivo e a data.
  - **Fila do feriado:** aplica pelo `PATCH /days`. Quem estava num turno coberto e não foi sugerido recebe folga, com uma opção marcada que lista os nomes e pode ser desligada. Turno sem sugestão não muda.
  - Os handlers da escala nos testes ficam em `test/mocks/scheduleHandlers.ts`.
