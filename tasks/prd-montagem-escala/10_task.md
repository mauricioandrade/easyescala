# Tarefa 10: scheduling: regras de horas (semana, média do mês, intervalo)

| Campo | Valor |
|---|---|
| Depende de | 8 |
| Paralelizável | sim (com 9, 11, 12) |
| Requisitos | RF-18, RF-24, RF-25 |
| Techspec | seções 3 e 7 |

## Objetivo

As regras `WEEKLY_HOURS`, `MONTHLY_AVERAGE` e `INTRA_SHIFT_BREAK` avisam com o excedente e a lei vigente.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/scheduling/domain/rule/ (WeeklyHoursRule, MonthlyAverageRule, IntraShiftBreakRule)
  - backend/src/test/java/br/com/easyescala/scheduling/domain/rule/ (WeeklyHoursRuleTest, MonthlyAverageRuleTest, IntraShiftBreakRuleTest)
- **Alterar:** —
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Semana: limite proporcional por dia quando a semana cruza mudança de lei; `facts` com horas, limite e excedente.
2. Média do mês: horas do mês ÷ (dias do mês ÷ 7) contra o limite (média ponderada por dia se o mês cruza a lei). Fórmula provisória **isolada** nesta classe.
3. Intervalo: > 6 h fora de 1–2 h; 4–6 h com < 15 min (parâmetros da data).

## Testes

- [x] Semana: 35 h não avisa; semana de 12 a 18/12/2026 com limite proporcional; 42 h exatas em 2027 não avisa
- [x] Média: 12x36 com 16 plantões de 12 h em mês de 31 dias mostra o excedente; meses de 28, 30 e 31 dias
- [x] Intervalo: 8 h com 30 min avisa; 8 h com 1 h não; 5 h com 10 min avisa

## Critérios de pronto

- [x] RF-24 e RF-25 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Média do mês: decisão de 22/12/2026 (fórmula provisória até conferir o art. 8º da Portaria 2.041).
- Feito:
  - Limites calculados em `WeeklyLimits` (soma do limite de cada dia). A semana cortada pelo fim do mês compara as horas já conhecidas com o limite inteiro.
  - Intervalo: a jornada é contada **sem** o intervalo (CLT art. 71, § 2º). Um turno 06:00–12:15 com 15 min tem 6 h e não pede 1 h. A faixa curta vale acima de 4 h; 4 h exatas não avisam.
  - Dias do mesmo funcionário com o mesmo problema de intervalo viram um só aviso, com todas as datas, para não encher o painel.
  - **Decidido em 23/12/2026: manter o aviso.** a 12x36 estoura o limite semanal semana sim, semana não (4 plantões). A techspec não a exclui de `WEEKLY_HOURS`, então o aviso aparece, além do da média do mês.
