# Tarefa 8: workforce: limite do plano, contador real e contagem na assinatura

| Campo | Valor |
|---|---|
| Depende de | 6 |
| Paralelizável | sim (com 7) |
| Requisitos | RF-04, RF-19, RF-20, RF-21, RF-22 |
| Techspec | seções 3 (Limite do plano), 5 (Assinatura), 7 |

## Objetivo

Cadastro (e, depois, readmissão) respeita o limite do plano com trava; a contagem de ativos é real no billing, na plataforma e no `GET /subscription`; arquivar setor enxerga os funcionários.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/workforce/service/EmployeeLimit.java
  - backend/src/main/java/br/com/easyescala/workforce/service/WorkforceActiveEmployeeCounter.java
  - backend/src/main/java/br/com/easyescala/workforce/service/WorkforceDepartmentUsage.java
  - backend/src/test/java/br/com/easyescala/workforce/service/EmployeeLimitPeakTest.java
  - backend/src/test/java/br/com/easyescala/workforce/EmployeeLimitIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/billing/SubscriptionService.java (+ `lockEmployeeLimit`)
  - backend/src/main/java/br/com/easyescala/billing/web/v1/ (SubscriptionV1 + `activeEmployees`, `nearEmployeeLimit`)
  - backend/src/main/java/br/com/easyescala/billing/service/NoEmployeesYetCounter.java (remover)
  - backend/src/main/java/br/com/easyescala/company/ (remover o `DepartmentUsage` provisório)
  - backend/src/main/java/br/com/easyescala/workforce/service/EmployeeService.java
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. `SubscriptionService.lockEmployeeLimit(companyId)`: `SELECT ... FOR UPDATE` na assinatura, devolve `maxActiveEmployees`.
2. `EmployeeLimit.ensureRoomFor(companyId, admissionDate)`: pico de ativos a partir da data (a data e cada admissão futura posterior, descontando desligamentos) + 1 ≤ limite, senão `422 employee-limit-reached` com "seu plano permite N funcionários; fale com o suporte".
3. Chamar no cadastro e quando a edição antecipa a admissão. Nunca em editar/transferir/desligar/consultar/convidar (RF-20).
4. `ActiveEmployeeCounter` real (ativos hoje) e `DepartmentUsage` real (não desligados com setor atual ou pendente no setor); remover os provisórios.
5. `GET /api/v1/subscription`: `activeEmployees` e `nearEmployeeLimit` (≥ 90%); rota aberta ao gestor.

## Testes

- [x] EmployeeLimitPeakTest: limite exato, admissão futura que estoura depois, desligamento futuro que libera vaga
- [x] EmployeeLimitIT: 10/10 bloqueia cadastro; edição continua; limite reduzido pelo platform admin não afeta edição; duas criações simultâneas na última vaga → só uma passa
- [x] SubscriptionControllerIT: 9 de 10 → `nearEmployeeLimit` true; 8 → false; gestor consegue ler
- [x] PlatformCompanyListIT: 7 ativos e 2 desligados → 7
- [x] StructureArchiveIT: setor com funcionário ativo → 422 com a contagem real

## Critérios de pronto

- [x] RF-19 a RF-22 atendidos; RF-04 completo
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

`workforce → billing` é permitido (techspec §3). Para a concorrência, use duas threads com `CountDownLatch` no IT.

- A trava ficou em `billing.EmployeeLimitLock.lockEmployeeLimit` (não no `SubscriptionService`, que passaria de 100 linhas). Exige transação aberta (`Propagation.MANDATORY`).
- Empresa sem assinatura não tem limite checado (nos testes as empresas nascem sem assinatura; em produção toda empresa tem). Revisar se o produto quiser outra regra.
- `EmployeeLimit.ensureRoomFor(companyId, períodoCandidato, funcionárioExcluído)`: o candidato é um período (admissão, desligamento), então quem já tem desligamento marcado não conta depois dele. A tarefa 10 (readmissão) deve chamar o mesmo método.
- A contagem de ativos é hoje (`WorkforceActiveEmployeeCounter`); `DepartmentUsage` conta não desligados com setor atual ou transferência futura para o setor (`DepartmentHeadcountRepository`). O SQL do setor atual ficou em `workforce/data/EmployeeSql`, compartilhado com a busca.
- O teste de concorrência ficou em `EmployeeLimitConcurrencyIT`.
