# Tarefa 17: Frontend: tela Configurar escala (Geral e Turnos) e menu

| Campo | Valor |
|---|---|
| Depende de | 4 |
| Paralelizável | sim (com 5, 6, 8) |
| Requisitos | RF-01, RF-02, RF-37 |
| Techspec | seção 6 |

## Objetivo

Admin acessa "Configurar escala" com as abas Geral (início da semana, comércio) e Turnos (lista, criar, editar, arquivar, faixas de café).

## Arquivos

- **Criar:**
  - frontend/src/views/ScheduleSetupView.tsx
  - frontend/src/components/schedule-setup/ (ScheduleSettingsForm, ShiftList, ShiftDialog)
  - frontend/src/services/ (scheduleSettingsService, shiftService)
  - frontend/src/hooks/ (useScheduleSettings, useShifts, useShiftForm)
  - frontend/src/types/schedule.ts
  - frontend/src/views/ScheduleSetupView.test.tsx
- **Alterar:**
  - frontend/src/AppRoutes.tsx
  - frontend/src/views/lazyViews.ts
  - frontend/src/utils/navItems.ts (+ teste)
  - frontend/src/test/mocks/handlers.ts
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Carregar a skill `react-frontend` antes de escrever.
2. Rota `/escala/configurar` só admin; menu "Configurar escala" só admin.
3. Abas com `Tabs`; as demais abas (Padrões, Feriados, Cobertura) entram nas tarefas 18 e 19.
4. `ShiftDialog`: código, nome, início, fim, horário de domingo/feriado opcional, intervalo, faixas de café; erros do backend junto do campo.

## Testes

- [x] ScheduleSetupView.test: salvar configurações; criar turno com faixas; código repetido mostra erro no campo; arquivar; estados carregando, vazio e erro
- [x] navItems: admin vê "Configurar escala"; gestor não

## Critérios de pronto

- [x] Navegação por teclado nos diálogos
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Referência: `views/StructureView` e `components/structure/*`.
- Feito:
  - `types/schedule.ts` foi escrito à mão: o `types/api.ts` não foi regenerado porque o backend local ainda não tem as rotas novas. Rode `npm run generate:api` quando o backend novo estiver no ar.
  - Os turnos ficaram com um seletor "Mostrar arquivados" (`CheckboxToggle`), não com abas dentro da aba.
  - As faixas de café entram num campo de texto separado por vírgula.
  - O `TextField` aceita `type="time"`.
  - O erro `shift-code-taken` aparece no campo "Código" (`hooks/shiftFormErrors.ts`).
  - O menu "Configurar escala" fica depois de "Funcionários", só para o admin.
