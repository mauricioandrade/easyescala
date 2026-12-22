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

- [ ] EmployeeLimitPeakTest: limite exato, admissão futura que estoura depois, desligamento futuro que libera vaga
- [ ] EmployeeLimitIT: 10/10 bloqueia cadastro; edição continua; limite reduzido pelo platform admin não afeta edição; duas criações simultâneas na última vaga → só uma passa
- [ ] SubscriptionControllerIT: 9 de 10 → `nearEmployeeLimit` true; 8 → false; gestor consegue ler
- [ ] PlatformCompanyListIT: 7 ativos e 2 desligados → 7
- [ ] StructureArchiveIT: setor com funcionário ativo → 422 com a contagem real

## Critérios de pronto

- [ ] RF-19 a RF-22 atendidos; RF-04 completo
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

`workforce → billing` é permitido (techspec §3). Para a concorrência, use duas threads com `CountDownLatch` no IT.
