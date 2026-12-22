# Tarefa 2: company: V7, LaborPolicyProvider, DepartmentDirectory e porta DepartmentUsage

| Campo | Valor |
|---|---|
| Depende de | — |
| Paralelizável | sim (com 1) |
| Requisitos | RF-09 (base), RF-04 (base) |
| Techspec | seções 3, 4 (V7), 7 |

## Objetivo

Unidades têm UF, município e arquivamento no banco; o limite semanal da lei é consultável por data; outros módulos consultam setores pela API pública do `company`.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V7__structure_archiving_and_labor_policies.sql
  - backend/src/main/java/br/com/easyescala/company/LaborPolicyProvider.java
  - backend/src/main/java/br/com/easyescala/company/LaborPolicyView.java
  - backend/src/main/java/br/com/easyescala/company/DepartmentDirectory.java
  - backend/src/main/java/br/com/easyescala/company/DepartmentView.java
  - backend/src/main/java/br/com/easyescala/company/DepartmentUsage.java
  - backend/src/main/java/br/com/easyescala/company/data/LaborPolicy.java + LaborPolicyRepository.java
  - backend/src/test/java/br/com/easyescala/company/LaborPolicyProviderIT.java
  - backend/src/test/java/br/com/easyescala/company/DepartmentDirectoryIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/company/data/Establishment.java
  - backend/src/main/java/br/com/easyescala/company/data/Department.java
  - backend/src/main/java/br/com/easyescala/company/data/EstablishmentRepository.java
  - backend/src/main/java/br/com/easyescala/company/data/DepartmentRepository.java
  - backend/src/main/java/br/com/easyescala/company/CompanyService.java (unidade padrão recebe UF/município da empresa)
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. V7 conforme a techspec §4: colunas novas em `establishments` (preencher `state`/`city` das linhas existentes com os da empresa antes do `NOT NULL`) e `departments`; índices únicos por nome (`lower`); tabela `labor_policies` (sem RLS, `GRANT SELECT` ao app) com os 3 períodos (44 h, 42 h desde 2026-12-16, 40 h desde 2027-12-16) e a fonte legal.
2. Entidades: `archive(by, now)`, `reactivate()`, `@Version`; `Establishment` com `state`/`city`.
3. `LaborPolicyProvider.forDate(LocalDate)` → `LaborPolicyView(weeklyHoursLimit, legalSource)`; data sem regra → exceção clara.
4. `DepartmentDirectory`: `findActive(companyId, id)`, `listActive(companyId)`, `listActiveIn(companyId, ids)`, nomes e unidade de cada setor (para os DTOs de outros módulos).
5. `DepartmentUsage` (interface, raiz do `company`): `long countBlockingEmployees(UUID departmentId)`. Implementação provisória que devolve 0, no padrão do `NoEmployeesYetCounter` (a tarefa 8 substitui).

## Testes

- [x] LaborPolicyProviderIT: 2026-12-15 → 44; 2026-12-16 → 42; 2027-12-15 → 42; 2027-12-16 → 40; data muito antiga sem regra
- [x] DepartmentDirectoryIT: setor arquivado não aparece em `findActive`; setor de outra empresa não aparece (RLS)
- [x] RlsIT/CompanyServiceIT continuam passando; unidade padrão nasce com a UF/município da empresa

## Critérios de pronto

- [x] Migration criada como arquivo novo e **não** aplicada no banco local (pedir ao usuário que rode); Testcontainers pode
- [x] Nenhum valor de limite legal no código Java (só na migration)
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

domain §3: limite legal é dado com vigência, nunca constante. `labor_policies` é global: não tem `company_id` nem RLS. A convenção coletiva (`LaborAgreement`) não entra agora.

**Feito (2026-12-22), notas para as próximas tarefas:**
- `Establishment(companyId, EstablishmentData(name, state, city), now)` cria unidade **não** padrão; `Establishment.createDefault(...)` e `Department.createDefault(...)` criam as padrão. `Department(establishment, name, now)` cria setor não padrão. Ambos com `@Version`, `archive(by, now)`, `reactivate()`, `isArchived()` (superclasse `ArchivableEntity`).
- V7 liga `app.bypass_rls` só dentro da própria transação para preencher UF/município das unidades existentes (o dono das tabelas também passa pela RLS, por causa do `FORCE`).
- `labor_policies` sem RLS e só com `SELECT` para o app (o `REVOKE` está na V7, porque os privilégios padrão da V1 dão DML em toda tabela nova).
- `DepartmentDirectory` só enxerga setores **e unidades** ativos. Para o histórico de setor do funcionário (tarefa 9), que pode citar setor arquivado, falta um método que devolva nomes inclusive de arquivados.
- `DepartmentUsage` tem a implementação provisória `company/service/NoEmployeesYetDepartmentUsage` (a tarefa 8 remove).
