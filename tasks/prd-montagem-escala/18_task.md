# Tarefa 18: Frontend: aba Padrões (editor e modelos)

| Campo | Valor |
|---|---|
| Depende de | 5, 17 |
| Paralelizável | sim (com 19) |
| Requisitos | RF-04, RF-05 |
| Techspec | seção 6 |

## Objetivo

Admin cria e edita padrões numa fila de posições (turno ou folga), partindo de um modelo pronto.

## Arquivos

- **Criar:**
  - frontend/src/components/schedule-setup/ (PatternList, PatternEditor, PatternTemplatePicker)
  - frontend/src/services/patternService.ts
  - frontend/src/hooks/ (usePatterns, usePatternForm)
  - frontend/src/components/schedule-setup/PatternEditor.test.tsx
- **Alterar:**
  - frontend/src/views/ScheduleSetupView.tsx
  - frontend/src/test/mocks/handlers.ts
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. `PatternEditor`: adicionar, remover e trocar posições com seletor acessível; flag 12x36; botão "a partir de modelo"; mostra o tamanho do ciclo.
3. Erro `pattern-length-locked` explicado.

## Testes

- [x] PatternEditor.test: criar a partir de 12x36 (2 posições); trocar posição; remover; erro de padrão em uso; teclado

## Critérios de pronto

- [x] RF-04 e RF-05 atendidos na tela
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Nenhuma.
- Feito:
  - `usePatterns`, `usePatternActions`, `usePatternForm`, `utils/patternRules.ts` e os componentes `Pattern*`. O modelo só tem trabalho/folga, então a tela pede também o turno que preenche os dias de trabalho.
  - Turno arquivado que um padrão ainda usa aparece como "Turno arquivado" no seletor e "?" na lista.
  - `ShiftArchiveButton` virou `ArchiveButton`, comum a turnos e padrões; `LabeledSelect` serve aos seletores fora de formulário (tarefa 19).
