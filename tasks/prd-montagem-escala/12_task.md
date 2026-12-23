# Tarefa 12: scheduling: gerador do ciclo, café, fila e saldo de feriados

| Campo | Valor |
|---|---|
| Depende de | 8 |
| Paralelizável | sim (com 9, 10, 11) |
| Requisitos | RF-10, RF-27, RF-29, RF-31, RF-33 |
| Techspec | seções 3 (Gerador; Feriados, saldo e fila) |

## Objetivo

Domínio puro que gera os dias de um funcionário a partir da atribuição, distribui o café, ordena a fila do feriado e calcula o saldo.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/scheduling/domain/generator/ (CycleGenerator, BreakPlanner, HolidayQueue)
  - backend/src/main/java/br/com/easyescala/scheduling/domain/holiday/HolidayBalance.java
  - backend/src/test/java/br/com/easyescala/scheduling/domain/generator/ (CycleGeneratorTest, BreakPlannerTest, HolidayQueueTest)
  - backend/src/test/java/br/com/easyescala/scheduling/domain/holiday/HolidayBalanceTest.java
- **Alterar:** —
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `CycleGenerator`: para cada dia permitido, a atribuição vigente dá o código; turno com horário de domingo/feriado; sem atribuição → `UNSET`.
2. `BreakPlanner`: por dia e turno, cada escalado vai para a faixa com menos gente (desempate: ordem da faixa, nome).
3. `HolidayQueue`: ordem por feriados trabalhados no ano, depois quem não trabalhou o último, depois nome; sugestão por turno com N da cobertura de feriado.
4. `HolidayBalance`: abertura + feriados trabalhados − `HOLIDAY_OFF` desde a abertura; 12x36 compensado não conta; lista de lançamentos.

## Testes

- [x] CycleGenerator: ciclo de 14 dias do posto em fevereiro/2027; troca de atribuição no meio do mês; domingo usa 06:00–13:00
- [x] BreakPlanner: 3 pessoas em 3 faixas → 1 por faixa; 4 pessoas → 2, 1, 1
- [x] HolidayQueue: Ana (1 feriado) antes de Bruno (3)
- [x] HolidayBalance: abertura 2 + 1 trabalhado − 1 folga = 2

## Critérios de pronto

- [x] Domínio sem Spring
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

O gerador não consulta banco: recebe a atribuição, os dias permitidos e os feriados.
- Feito:
  - `CycleGenerator(shifts, holidays).generate(EmployeePlan)`; `Shift.workOn(day, dayType)` monta o dia de trabalho e também serve ao `PATCH` da tarefa 14.
  - `BreakPlanner(shifts, nomes).plan(dias)` mantém e conta os cafés já marcados. Ao regerar só alguns funcionários, passe todos os dias do setor, e só os novos recebem faixa.
  - Faixas fora do horário de domingo/feriado são ignoradas; turno sem faixa fica sem horário de café.
  - `HolidayQueue(candidatos).suggest(cobertura)` preenche um turno por vez, sem repetir pessoa. Os candidatos chegam já filtrados por quem está disponível.
  - `HolidayBalance.calculate(HolidayOpening, HolidayRecord)`: conta a partir da data da abertura, inclusive; saldo negativo é folga tirada antes. Feriado compensado da 12x36 não conta no saldo nem nos feriados trabalhados no ano.
  - Testes: `ShiftFixtures` (turnos M/T e `pattern("MM-T")`).
