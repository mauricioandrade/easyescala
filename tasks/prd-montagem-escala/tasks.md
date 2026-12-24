# Tasks: Montagem da escala

PRD: `prd.md` · Techspec: `techspec.md`

| # | Tarefa | Depende de | Paralelizável | Status |
|---|---|---|---|---|
| 1 | company: V10 com os parâmetros da lei com vigência | — | sim (com 2, 3, 4) | feita |
| 2 | company: V11, feriados nacionais e locais e HolidayCalendar | — | sim (com 1, 3, 4) | feita |
| 3 | workforce: EmployeeRoster (quem está no setor em cada dia) | — | sim (com 1, 2, 4) | feita |
| 4 | scheduling: esqueleto hexagonal, V12, configurações gerais e turnos | — | sim (com 1, 2, 3) | feita |
| 5 | scheduling: padrões de escala e modelos prontos | 4 | sim (com 6, 8, 17) | feita |
| 6 | scheduling: cobertura mínima por setor | 4 | sim (com 5, 8, 17) | feita |
| 7 | scheduling: V13 e atribuição de padrão ao funcionário | 3, 5 | não | feita |
| 8 | scheduling: núcleo do motor, horas planejadas e regras que bloqueiam | 1 | sim (com 5, 6, 17) | feita |
| 9 | scheduling: regras de descanso (interjornada, 6 dias, 2 repousos) | 8 | sim (com 10, 11, 12) | feita |
| 10 | scheduling: regras de horas (semana, média do mês, intervalo) | 8 | sim (com 9, 11, 12) | feita |
| 11 | scheduling: domingo, feriado sem folga, cobertura e café | 8 | sim (com 9, 10, 12) | feita |
| 12 | scheduling: gerador do ciclo, café, fila e saldo de feriados | 8 | sim (com 9, 10, 11) | feita |
| 13 | scheduling: V14, gerar, regerar e ver a grade | 2, 6, 7, 9, 10, 11, 12 | não | feita |
| 14 | scheduling: editar dias em lote | 13 | sim (com 15, 16, 21) | feita |
| 15 | scheduling: publicar e avisos conhecidos | 13 | sim (com 14, 16, 21) | feita |
| 16 | scheduling: fila do feriado, saldo de feriados e prévia da atribuição | 13 | sim (com 14, 15, 21) | feita |
| 17 | Frontend: tela Configurar escala (Geral e Turnos) e menu | 4 | sim (com 5, 6, 8) | feita |
| 18 | Frontend: aba Padrões (editor e modelos) | 5, 17 | sim (com 19) | feita |
| 19 | Frontend: abas Feriados e Cobertura | 2, 6, 17 | sim (com 18) | feita |
| 20 | Frontend: padrão e saldo de feriados no detalhe do funcionário | 16, 21 | sim (com 22) | feita |
| 21 | Frontend: tela Escala (gerar, grade, totais, cobertura e problemas) | 13 | sim (com 14, 15, 16) | feita |
| 22 | Frontend: edição na grade (seleção, valores, café, regerar) | 14, 21 | sim (com 20) | feita |
| 23 | Frontend: publicar, avisos conhecidos e fila do feriado | 15, 16, 22 | não | feita |
| 24 | E2E do fluxo principal | 17 a 23 | não | feita |
| 25 | Correção do QA: avisar quando não há escala do mês anterior | 24 | sim (com 27) | pendente |
| 26 | Correção do QA: item do painel de problemas leva à célula | 25 | não | pendente |
| 27 | Correção do QA: campo "Turno do modelo" dentro da caixa | 24 | sim (com 25) | pendente |

Status possíveis: pendente · em andamento · feita · bloqueada

## Ondas de execução

- **Onda 1:** 1, 2, 3, 4
- **Onda 2:** 5, 6, 8, 17
- **Onda 3:** 7, 9, 10, 11, 12, 18, 19
- **Onda 4:** 13
- **Onda 5:** 14, 15, 16, 21
- **Onda 6:** 20, 22
- **Onda 7:** 23
- **Onda 8:** 24 (E2E)
- **Onda 9 (bugs do `qa.md`):** 25, 27
- **Onda 10 (bugs do `qa.md`):** 26, com o E2E atualizado

Migrations: V10 (tarefa 1), V11 (2), V12 (4), V13 (7), V14 (13), V15 (turno de 24 h), V16 (jornada diária). Todas aplicadas no banco local em 2026-12-24.
