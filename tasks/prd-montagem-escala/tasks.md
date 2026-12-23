# Tasks: Montagem da escala

PRD: `prd.md` · Techspec: `techspec.md`

| # | Tarefa | Depende de | Paralelizável | Status |
|---|---|---|---|---|
| 1 | company: V10 com os parâmetros da lei com vigência | — | sim (com 2, 3, 4) | pendente |
| 2 | company: V11, feriados nacionais e locais e HolidayCalendar | — | sim (com 1, 3, 4) | pendente |
| 3 | workforce: EmployeeRoster (quem está no setor em cada dia) | — | sim (com 1, 2, 4) | pendente |
| 4 | scheduling: esqueleto hexagonal, V12, configurações gerais e turnos | — | sim (com 1, 2, 3) | pendente |
| 5 | scheduling: padrões de escala e modelos prontos | 4 | sim (com 6, 8, 17) | pendente |
| 6 | scheduling: cobertura mínima por setor | 4 | sim (com 5, 8, 17) | pendente |
| 7 | scheduling: V13 e atribuição de padrão ao funcionário | 3, 5 | não | pendente |
| 8 | scheduling: núcleo do motor, horas planejadas e regras que bloqueiam | 1 | sim (com 5, 6, 17) | pendente |
| 9 | scheduling: regras de descanso (interjornada, 6 dias, 2 repousos) | 8 | sim (com 10, 11, 12) | pendente |
| 10 | scheduling: regras de horas (semana, média do mês, intervalo) | 8 | sim (com 9, 11, 12) | pendente |
| 11 | scheduling: domingo, feriado sem folga, cobertura e café | 8 | sim (com 9, 10, 12) | pendente |
| 12 | scheduling: gerador do ciclo, café, fila e saldo de feriados | 8 | sim (com 9, 10, 11) | pendente |
| 13 | scheduling: V14, gerar, regerar e ver a grade | 2, 6, 7, 9, 10, 11, 12 | não | pendente |
| 14 | scheduling: editar dias em lote | 13 | sim (com 15, 16, 21) | pendente |
| 15 | scheduling: publicar e avisos conhecidos | 13 | sim (com 14, 16, 21) | pendente |
| 16 | scheduling: fila do feriado, saldo de feriados e prévia da atribuição | 13 | sim (com 14, 15, 21) | pendente |
| 17 | Frontend: tela Configurar escala (Geral e Turnos) e menu | 4 | sim (com 5, 6, 8) | pendente |
| 18 | Frontend: aba Padrões (editor e modelos) | 5, 17 | sim (com 19) | pendente |
| 19 | Frontend: abas Feriados e Cobertura | 2, 6, 17 | sim (com 18) | pendente |
| 20 | Frontend: padrão e saldo de feriados no detalhe do funcionário | 16, 21 | sim (com 22) | pendente |
| 21 | Frontend: tela Escala (gerar, grade, totais, cobertura e problemas) | 13 | sim (com 14, 15, 16) | pendente |
| 22 | Frontend: edição na grade (seleção, valores, café, regerar) | 14, 21 | sim (com 20) | pendente |
| 23 | Frontend: publicar, avisos conhecidos e fila do feriado | 15, 16, 22 | não | pendente |
| 24 | E2E do fluxo principal | 17 a 23 | não | pendente |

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

Migrations: V10 (tarefa 1), V11 (2), V12 (4), V13 (7), V14 (13). Eu crio os arquivos; o usuário aplica no banco local.
