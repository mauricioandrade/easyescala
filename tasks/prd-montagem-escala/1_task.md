# Tarefa 1: company: V10 com os parâmetros da lei com vigência

| Campo | Valor |
|---|---|
| Depende de | — |
| Paralelizável | sim (com 2, 3, 4) |
| Requisitos | RF-18, RF-21 a RF-27 |
| Techspec | seções 3 (Motor de regras) e 4 (`labor_policies`) |

## Objetivo

A `labor_policies` traz todos os parâmetros legais que o motor usa, com vigência, e o `LaborPolicyProvider` os expõe.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V10__labor_policy_parameters.sql
  - backend/src/test/java/br/com/easyescala/company/LaborPolicyParametersIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/company/data/LaborPolicy.java
  - backend/src/main/java/br/com/easyescala/company/LaborPolicyView.java
  - backend/src/main/java/br/com/easyescala/company/LaborPolicyProvider.java
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `V10`: adicionar as colunas da techspec §4 com `NOT NULL`, preenchendo as 3 vigências (`min_weekly_rest_days` = 1 até 15/12/2026 e 2 depois) e `rule_sources` (jsonb) com a fonte de cada `RuleCode`.
2. Mapear as colunas em `LaborPolicy` (`@Immutable`) e ampliar `LaborPolicyView` (durações como `Duration`, horários como `LocalTime`, fontes como `Map<String, String>`).
3. Manter o `REVOKE` de escrita para o papel da app.

## Testes

- [x] LaborPolicyParametersIT: 15/12/2026 → 1 repouso e 44 h; 16/12/2026 → 2 repousos e 42 h; 16/12/2027 → 40 h; interjornada 11 h, hora noturna 22:00–05:00 com 52min30s; fonte de `INTER_SHIFT_REST` = "CLT art. 66"
- [x] LaborPolicyProviderIT existente continua verde

## Critérios de pronto

- [x] Nenhum limite legal novo como constante no código
- [x] `V10` criada e **não aplicada** no banco local (pedir ao usuário)
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Seguir o `V7`. A techspec previa os feriados também no `V10`; eles foram para o `V11` (tarefa 2) para que cada tarefa tenha a sua migration. Numeração final: V10 (lei), V11 (feriados), V12 (configuração da escala), V13 (atribuições), V14 (escala do mês).
- Feito: `night_start`/`night_end` viraram `night_start_minute`/`night_end_minute` (int, minuto do dia), porque `hibernate.jdbc.time_zone: UTC` desloca `LocalTime` em colunas `time`. Techspec §4 e a nota da tarefa 4 atualizadas. Parâmetros novos em `company/LaborRuleParameters` (records `Rest`, `Breaks`, `Sunday`, `Night`), acessíveis por `LaborPolicyView.rules()`. `rule_sources` também tem `NIGHT_HOURS`.
