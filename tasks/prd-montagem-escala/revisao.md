# Revisão: Montagem da escala mensal

Data: 2026-12-24 · Diff: `git diff main...HEAD` (branch `feat/montagem-escala`, até e7506c1)

Áreas revisadas:
- **Backend:** domínio e motor de regras, serviços, SQL, migrations `V10` a `V16`, controllers e `SecurityConfig`.
- **Frontend:** todo o código de produção (services, hooks, utils, componentes e views), exceto o `types/api.ts`, que é gerado.
- **Testes:** no backend, leitura dos testes de isolamento e de parte das regras; nos demais, só os nomes. Os testes do frontend não foram lidos, só listados.
- **Padrões:** busca mecânica por linhas longas, arquivos grandes, comentários, logs e imports entre camadas.

O que foi executado: três testes temporários, já apagados, para confirmar os itens 1 a 3. A suíte completa, o lint e o build **não** foram rodados aqui; o último resultado deles é o do [qa.md](qa.md).

O que está bom:
- **Isolamento:** o tenant sai sempre da sessão, o SQL usa só parâmetros ligados e as tabelas novas têm RLS com `FORCE`.
- **Limites da lei:** vêm todos de `LaborPolicyProvider`, resolvidos por data. Não há constante legal no código nem regra trabalhista no frontend.
- **Concorrência da escala:** cada gravação confere e incrementa a versão, e a publicação recalcula os avisos no servidor.

## Crítico

Nenhum. Os itens 1 e 2 são bugs, mas exigem uma combinação incomum (turno noturno na virada do mês ou no dia da transferência), não perdem dados e não expõem nada.

## Importante

| # | Arquivo:linha | Problema | Sugestão |
|---|---|---|---|
| 1 | `backend/.../scheduling/application/service/ScheduleContextLoader.java:47` | O contexto não traz os primeiros dias do **mês seguinte**. Confirmado: com março já gerado e turno às 05:00 no dia 1, colocar 22:00–06:00 em 28/02 é aceito (200) e fevereiro não mostra nada. A sobreposição só aparece em março. O RF-16 manda recusar ao salvar. Se os dois meses já estiverem publicados, nenhum pode ser corrigido. | Carregar também o dia 1 do mês seguinte, quando existir escala, e usá-lo ao menos no `OverlapRule`. Decidir se a interjornada também avisa no mês que está sendo editado. |
| 2 | `backend/.../scheduling/application/service/ScheduleContextLoader.java:54` | Numa **transferência no meio do mês**, os dias do mesmo mês no outro setor ficam fora do contexto. Confirmado: noite de 09/02 na Pista (até 06:00) e manhã de 10/02 no Caixa (05:00) são salvas, e **nenhuma** das duas escalas avisa. Dias seguidos também são contados separados: 9 num setor e 19 no outro, em vez de 28. A tarefa 13 registrou o limite para interjornada e repouso, mas não que a sobreposição passa. | Buscar os dias do mês em outros setores e usá-los só como contexto das regras, sem mostrar na grade nem contar na cobertura. `belongsToItsDepartment` já escolhe o setor certo por dia. |
| 3 | `backend/.../scheduling/domain/rule/WeeklyRestRule.java:24` e `WeeklyHoursRule.java:25` | O aviso da semana dividida entre dois meses sai **nos dois**, mesmo quando todos os dias trabalhados são do mês anterior. Confirmado: trabalho de 26 a 31/07/2027 gera o mesmo aviso em julho e em agosto. Agosto pede confirmação de algo que não dá para corrigir ali, e o clique no aviso não leva a nenhuma célula. Contraria o contrato em `ScheduleRule.java:7`. | Só reportar a semana se ela tiver dia trabalhado dentro do mês, como já faz o `ConsecutiveWorkDaysRule`. Incluir o caso nas tabelas dos dois testes. |
| 4 | `backend/src/test/.../scheduling/PatternIT.java`, `ScheduleSettingsIT.java`, `HolidayQueueIT.java`, `PatternAssignmentPreviewIT.java` | Faltam testes de isolamento que `tests.md` §6 exige para **todo** endpoint. Sem prova de empresa A × B: editar, arquivar e reativar padrão, fila de feriado e prévia. Sem prova de gestor recusado ao gravar: configurações da escala. O código lido está certo; falta a proteção contra regressão. | Acrescentar os casos, todos esperando 404. |
| 5 | `e2e/tests/escala.spec.ts:37` e `e2e/support/escala.ts:88` | O E2E monta sempre 02/2027, mas atribui o padrão com a data de hoje. A partir de fevereiro de 2027 os primeiros dias do mês ficam sem padrão, e depois o mês inteiro. O teste vai quebrar sem o código mudar. | Calcular mês, âncoras e feriado a partir da data atual (ex.: o mês que vem). |

## Sugestão

| Arquivo:linha | Problema | Sugestão |
|---|---|---|
| `backend/.../application/service/PatternService.java:91` | Um padrão com turno arquivado não pode ser salvo, nem para mudar só o nome (422). | Exigir turno ativo só nas posições que mudaram. |
| `backend/.../application/service/DraftGenerator.java:48` | Padrão com turno arquivado continua gerando dias com esse turno, sem aviso. | Decisão de produto: manter, avisar ao arquivar ou deixar o dia vazio. |
| `backend/.../application/service/KnownWarningService.java:73` e `frontend/.../schedule/KnownWarningList.tsx:18` | A lista mostra só as pessoas do setor aberto. O gestor vê "Desfazer" num aviso que inclui outro setor e recebe "não encontrado"; o admin desfaz para todos sem saber. | Devolver se o usuário pode desfazer e quantas pessoas de fora do setor o aviso inclui. |
| `backend/.../scheduling/domain/KnownWarning.java:17` | O aviso conhecido vale para regra + funcionário. Aceitar 9 h de descanso também esconde da confirmação um futuro caso de 2 h. Segue a techspec e o RF-34, mas `domain.md` §4 fala em regra + funcionários + **padrão**. | Decidir qual texto vale e alinhar o outro. |
| `AssignmentJdbcAdapter.java:26` | Trocar o padrão apaga as atribuições que ainda não começaram, e a auditoria só registra a criação da nova. | Registrar na auditoria que houve substituição. |
| `backend/.../application/service/CoverageService.java:38` | A cobertura é conferida e depois gravada, sem trava. Dois admins salvando ao mesmo tempo podem passar os dois pela checagem. | Travar a linha do setor antes de conferir. |
| `backend/.../application/service/HolidayBalances.java:62` | Consulta a regra da lei uma vez por feriado trabalhado em 12x36, para cada pessoa, a cada edição. | Buscar as regras do período de uma vez. Não é urgente: o QA mediu até 186 ms com 50 pessoas. |
| `backend/.../scheduling/domain/BreakSlots.java:31` | Só o início do café precisa estar dentro do turno; o café pode terminar depois dele. | Conferir também início + duração. |
| `frontend/src/components/schedule/` | Usa `CheckboxToggle` e `LabeledSelect`, que ficam em `schedule-setup/`. | Mover os dois para `components/`. |
| `LaborPolicy.java:81`, `PatternTemplate.java:9`, `ContextBuilder.java:87`, `PatternDays.tsx:20`, `ShiftDialog.tsx:9`, `ScheduleGrid.edit.test.tsx:39` | Linhas com mais de 120 caracteres. | Quebrar. |
| `e2e/support/escala.ts` (104), `PatternEditor.test.tsx` (110), `ScheduleSetupView.test.tsx` (105) | Arquivos com mais de 100 linhas. | Separar ao mexer neles. |

## Veredito (antes das correções)

**Precisa de ajustes.** 0 críticos, 5 importantes, 11 sugestões.

Os itens 1 a 3 são da mesma família: o que o motor enxerga nas bordas do mês e do setor. Vale corrigi-los juntos. Os itens 4 e 5 são só de teste.

## Correções aplicadas (2026-12-24)

| Item | O que mudou |
|---|---|
| 1. Virada do mês | O contexto passou a trazer o dia 1 do mês seguinte (`ElsewhereDays.nextMonth`), usado só pelo `OverlapRule`. A noite de 28/02 que invade 01/03 é recusada (422). A interjornada na virada continua aparecendo só no mês seguinte, como antes. |
| 2. Transferência no meio do mês | O contexto traz os dias do mês em outro setor (`ElsewhereDays.month`), conferidos com o `workforce`. Sobreposição, interjornada, dias seguidos, repouso, horas da semana, média do mês, domingos e folga de feriado contam a pessoa inteira. Na grade, só o total da semana inclui o outro setor; as células, o total do mês e a cobertura seguem só com o setor. |
| 3. Semana repetida | A semana só é reportada se tiver um dia trabalhado deste mês e deste setor. |
| 4. Isolamento | Novo `SchedulingIsolationIT`: padrões, fila de feriado, prévia e configurações da escala. |
| 5. E2E | Datas calculadas (`e2e/support/scheduleDates.ts`): sempre o próximo fevereiro que ainda não começou. |

Testes novos: `ElsewhereDaysRulesTest`, `ScheduleElsewhereIT`, `SchedulingIsolationIT` e mais casos em `WeeklyRestRuleTest` e `WeeklyHoursRuleTest`.

Verificações depois das correções: `./mvnw verify` passou e o E2E passou (5/5), também com a data de hoje simulada em 01/03/2027. O frontend não mudou, por isso os testes dele não foram rodados de novo.

**Veredito: pronto para PR.** As 11 sugestões seguem abertas; da lista de linhas longas, só a do `ContextBuilder` foi resolvida.

## Decisões do usuário (2026-12-24)

- **Aviso conhecido:** continua valendo para regra + funcionários, em qualquer ocorrência, mesmo mais grave que a aceita. A visão (§5) e o `domain.md` (§4) foram alinhados a isso.
- **Padrão com turno arquivado:** continua como está. O padrão segue gerando dias com o turno, e só pode ser salvo depois de trocar o turno arquivado.

Com isso, três sugestões estão encerradas sem mudança de código (`KnownWarning.java`, `DraftGenerator.java` e `PatternService.java`). Restam 8 abertas.
