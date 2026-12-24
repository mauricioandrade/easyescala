# Tarefa 13: scheduling: V14, gerar, regerar e ver a grade

| Campo | Valor |
|---|---|
| Depende de | 2, 6, 7, 9, 10, 11, 12 |
| Paralelizável | não |
| Requisitos | RF-10, RF-11, RF-13, RF-14, RF-15, RF-18, RF-19, RF-36, RF-38 |
| Techspec | seções 3, 4 e 5 (Escala do mês) |

## Objetivo

Admin e gestor geram o rascunho do mês de um setor, regeram funcionários e veem a grade com totais, cobertura e violações.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V14__create_monthly_schedules.sql
  - backend/src/main/java/br/com/easyescala/scheduling/domain/ (MonthlySchedule)
  - backend/src/main/java/br/com/easyescala/scheduling/application/ (GenerateScheduleUseCase, ViewScheduleUseCase, ScheduleRepositoryPort, LaborRulesPort, HolidayPort, ScheduleContextLoader, serviços)
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/out/company/ (LaborRulesAdapter, HolidayAdapter)
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/ (ScheduleControllerV1, ScheduleGridV1 e mappers)
  - backend/src/test/java/br/com/easyescala/scheduling/ScheduleGenerationIT.java
  - backend/src/test/java/br/com/easyescala/scheduling/ScheduleScopeIsolationIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/out/persistence/
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `V14`: `monthly_schedules`, `day_assignments`, `work_segments`, `known_warnings`, `known_warning_employees`, com RLS.
2. `ScheduleContextLoader` monta o contexto: roster, atribuições, feriados da unidade, `EffectiveRules` por data distinta, cobertura, configurações, 6 dias anteriores dos funcionários em qualquer escala.
3. `GET /api/v1/schedules/{departmentId}/{month}` (404 `schedule-not-generated` quando não existe), `POST .../generate` (`409 schedule-exists`), `POST .../regenerate` (`If-Match`) com a resposta `ScheduleGridV1` e `ETag`.
4. Auditoria `schedule.generated` e `schedule.regenerated`.

## Testes

- [x] ScheduleGenerationIT: gerar fevereiro/2027 com o ciclo de 14 dias; admitido no dia 15 com dias travados; regerar só Ana; mudar padrão não altera o rascunho; transferido no meio do mês; aviso de interjornada vindo do mês anterior; empresa SUSPENDED não gera
- [x] ScheduleScopeIsolationIT: gestor do setor A em cada rota do setor B → 404; empresa A × B

## Critérios de pronto

- [x] RF-10, RF-11, RF-13, RF-14 atendidos
- [x] `V14` criada e não aplicada no banco local
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

É a tarefa que liga domínio e módulos. Consultas em lote; o domínio continua sem Spring.
- Feito:
  - **Dias fora do setor:** a grade só considera os dias em que o `workforce` diz que a pessoa está no setor. Se ela for desligada ou transferida depois de gerar, os dias seguintes ficam travados e saem das contas, sem apagar a linha no banco. Quem entra no setor depois de gerar aparece com dias `UNSET`.
  - **Motivo da trava:** `RosterEntry.awayDays` (API do `workforce`) traz `BEFORE_ADMISSION`, `DISMISSED` ou `OTHER_DEPARTMENT`; vai em `cells[].locked`. Célula travada tem `kind` nulo.
  - **Histórico:** o contexto traz os domingos necessários do mês anterior (o maior limite de semanas da lei, hoje 28 dias), e não só 6 dias. Assim, "dias seguidos" também mostra a sequência inteira.
  - **Transferência no meio do mês:** a escala do setor novo não enxerga os dias do mesmo mês no setor antigo (techspec §3 só pede os 6 dias antes do mês). Interjornada e repouso no dia da troca de setor não são avisados. **Corrigido na revisão:** as regras agora veem esses dias (`ElsewhereDays`).
  - **Mês fora de ±24 meses** → `422 month-out-of-range`; mês inválido → 400.
  - **Para a tarefa 14:** `ScheduleContextLoader.load(companyId, month, dias)` aceita os dias editados; falta passar os `priorKinds` (hoje `Map.of()`). `replaceEmployees` troca todos os dias dos funcionários da lista e sobe a versão.
  - **Para a tarefa 15:** `knownWarnings` ainda vai vazio no `ScheduleContextLoader`; as tabelas já existem na `V14`. `published_at`/`published_by` já são lidos e saem na grade (`publishedBy` é o id do usuário).
  - **Para a tarefa 16:** `holidayBalance` ainda não está em `rows[]`.
  - Testes: `ScheduleIntegrationTest` (empresa com Pista e turnos M/T, relógio em 02/01/2027) e `ScheduleApi`. O `verify` roda em 1min25 com `./mvnw verify -DforkCount=3 -DreuseForks=true`.
