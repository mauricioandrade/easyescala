# Tarefa 16: scheduling: fila do feriado, saldo de feriados e prévia da atribuição

| Campo | Valor |
|---|---|
| Depende de | 13 |
| Paralelizável | sim (com 14, 15, 21) |
| Requisitos | RF-07, RF-31, RF-32, RF-33 |
| Techspec | seções 3 e 5 |

## Objetivo

Rotas da fila do feriado, do saldo (consulta e abertura) e da prévia da atribuição de padrão.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/scheduling/application/ (HolidayBalanceUseCase, HolidayBalanceRepositoryPort, serviços)
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/HolidayBalanceControllerV1.java
  - backend/src/test/java/br/com/easyescala/scheduling/HolidayQueueIT.java
  - backend/src/test/java/br/com/easyescala/scheduling/HolidayBalanceIT.java
  - backend/src/test/java/br/com/easyescala/scheduling/PatternAssignmentPreviewIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/ScheduleControllerV1.java
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/PatternAssignmentControllerV1.java
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/out/persistence/
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `GET .../holiday-queue?date=` (`422 not-a-holiday`).
2. `GET /api/v1/employees/{id}/holiday-balance`; `PUT .../holiday-balance/opening` só admin (gestor → 404).
3. `POST /api/v1/employees/{id}/pattern-assignments/preview`: 4 semanas a partir de `validFrom`, só regras por funcionário.
4. Auditoria `holiday-balance.opening-set`.

## Testes

- [x] HolidayQueueIT: ordem e sugestão por turno; data comum → 422
- [x] HolidayBalanceIT: abertura 2; feriado trabalhado soma; folga de feriado baixa; gestor não abre saldo
- [x] PatternAssignmentPreviewIT: ajustes que formam 9 dias seguidos trazem o aviso

## Critérios de pronto

- [x] RF-07, RF-31 a RF-33 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Saldo considera a escala publicada de cada setor e mês, ou o rascunho se não houver publicada.
- Feito:
  - **Saldo:** conta todas as escalas atuais do funcionário (passadas e futuras), só nos dias em que ele estava no setor daquela escala, com os feriados da unidade do setor. `EmployeePostings` (API nova do `workforce`) confere o setor de cada dia. Vai também em `rows[].holidayBalance` da grade.
  - **Abertura:** cada `PUT` grava uma linha nova; vale a mais recente. A resposta traz `opening` com a observação, para a tela preencher o formulário.
  - **Fila:** pede a escala gerada (`404 schedule-not-generated`), conta só os feriados antes da data e tira quem está de férias, atestado ou afastado no dia. Turno arquivado não entra na sugestão.
  - **Prévia:** 28 dias a partir de `validFrom`, sem olhar o que está escalado antes. Um problema que cruza o mês aparece uma vez só.
