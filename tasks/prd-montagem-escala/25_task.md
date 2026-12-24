# Tarefa 25: Avisar quando não há escala do mês anterior

| Campo | Valor |
|---|---|
| Depende de | 24 |
| Paralelizável | sim (com 27) |
| Requisitos | RF-19; PRD §6, caminho alternativo "Primeiro mês" |
| Techspec | seções do contexto das regras e da API da grade |

## Objetivo

Quando o setor não tem escala do mês anterior no sistema, a tela avisa que as regras que olham para trás usaram só o mês atual (bug 1 do `qa.md`).

## Arquivos

- **Criar:**
  - frontend/src/components/schedule/FirstMonthNotice.tsx
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/scheduling/application/service/ScheduleViewer.java, application/port/in/ScheduleView.java
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/ (ScheduleGridV1, ScheduleGridMapperV1)
  - backend/src/test/java/br/com/easyescala/scheduling/ScheduleGenerationIT.java
  - frontend/src/types/ (api.ts gerado, scheduleGrid.ts) e frontend/src/test/fixtures/scheduleGrid.ts
  - frontend/src/components/schedule/ViolationPanel.tsx
  - frontend/src/views/ScheduleView.test.tsx
- **Não tocar:** migrations já aplicadas (V1–V16), `.env`

## Passos

1. Backend: a grade ganha `previousMonthScheduled` (booleano): existe escala do mesmo setor no mês anterior, em rascunho ou publicada. Usar o repositório de escalas que já existe; sem migration.
2. O campo vai em todas as respostas da grade (ver, gerar, regerar, editar e publicar).
3. Regenerar os tipos com `npm run generate:api` (backend rodando) e carregar a skill `react-frontend`.
4. No painel, com `previousMonthScheduled: false`, mostrar um texto como "Não há escala de janeiro neste setor. Descanso, dias seguidos e domingos foram conferidos só com os dias deste mês." O texto aparece também quando não há nenhum problema.

## Testes

- [x] ScheduleGenerationIT: sem mês anterior → `false`; com mês anterior gerado → `true`; escala do mês anterior só em outro setor → `false`
- [x] ScheduleEditIT ou equivalente: a resposta da edição mantém o valor
- [x] ScheduleView.test: o aviso aparece no primeiro mês, inclusive sem problemas, e some quando há mês anterior

## Critérios de pronto

- [x] O aviso aparece ao gerar o primeiro mês e some no mês seguinte
- [x] O aviso não é uma violação: não pede confirmação ao publicar nem entra no snapshot
- [x] Comando de verificação passa: `(cd backend && ./mvnw verify) && cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

- É uma informação da tela, não uma regra trabalhista: não criar `RuleCode`.
- Funcionário transferido: o critério é o setor da escala, não cada pessoa.
- Os testes ficaram em `SchedulePreviousMonthIT` e `FirstMonthNotice.test.tsx`: `ScheduleGenerationIT`, `ScheduleEditIT` e `ScheduleView.test.tsx` passariam de 100 linhas.
