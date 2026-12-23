# Tarefa 19: Frontend: abas Feriados e Cobertura

| Campo | Valor |
|---|---|
| Depende de | 2, 6, 17 |
| Paralelizável | sim (com 18) |
| Requisitos | RF-08, RF-09 |
| Techspec | seção 6 |

## Objetivo

Admin vê e cadastra feriados por unidade e ano e define a cobertura mínima de cada setor.

## Arquivos

- **Criar:**
  - frontend/src/components/schedule-setup/ (HolidayList, HolidayDialog, CoverageTable)
  - frontend/src/services/ (holidayService, coverageService)
  - frontend/src/hooks/ (useHolidays, useCoverage)
  - frontend/src/components/schedule-setup/HolidayList.test.tsx
  - frontend/src/components/schedule-setup/CoverageTable.test.tsx
- **Alterar:**
  - frontend/src/views/ScheduleSetupView.tsx
  - frontend/src/test/mocks/handlers.ts
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Feriados: seletor de unidade e ano; nacionais sem botão de remover; diálogo para estadual/municipal.
3. Cobertura: seletor de setor; tabela turno × (dia útil, sábado, domingo, feriado) com campos numéricos rotulados; salvar com `If-Match`.

## Testes

- [ ] HolidayList.test: lista nacionais e locais; criar municipal; data repetida mostra erro
- [ ] CoverageTable.test: editar e salvar; 412 mostra aviso de dados alterados

## Critérios de pronto

- [ ] RF-08 e RF-09 atendidos na tela
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Nenhuma.
