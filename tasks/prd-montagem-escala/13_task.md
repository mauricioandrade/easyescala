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

- [ ] ScheduleGenerationIT: gerar fevereiro/2027 com o ciclo de 14 dias; admitido no dia 15 com dias travados; regerar só Ana; mudar padrão não altera o rascunho; transferido no meio do mês; aviso de interjornada vindo do mês anterior; empresa SUSPENDED não gera
- [ ] ScheduleScopeIsolationIT: gestor do setor A em cada rota do setor B → 404; empresa A × B

## Critérios de pronto

- [ ] RF-10, RF-11, RF-13, RF-14 atendidos
- [ ] `V14` criada e não aplicada no banco local
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

É a tarefa que liga domínio e módulos. Consultas em lote; o domínio continua sem Spring.
