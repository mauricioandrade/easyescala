# Tarefa 4: Módulo company: empresa, unidade e setor padrão, e RLS provado

| Campo | Valor |
|---|---|
| Depende de | 3 |
| Paralelizável | sim (com 5) |
| Requisitos | RF-01, RF-02, RF-17 |
| Techspec | seções 3, 4 (V3), 12 |

## Objetivo

O `company` cria uma empresa com 1 unidade e 1 setor padrão numa transação e expõe o `CompanyDirectory`; o RLS das tabelas está provado por teste.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V3__create_companies.sql
  - backend/src/main/java/br/com/easyescala/company/CompanyService.java, CompanyDirectory.java, NewCompany.java, CompanyCreated (record)
  - backend/src/main/java/br/com/easyescala/company/data/ (Company, Establishment, Department + repositórios)
  - backend/src/test/java/br/com/easyescala/company/CompanyServiceIT.java
  - backend/src/test/java/br/com/easyescala/company/RlsIT.java
- **Alterar:** —
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. V3 com as três tabelas, constraints, `ENABLE`/`FORCE ROW LEVEL SECURITY` e políticas (companies por `id`).
2. `CompanyService.create(NewCompany)`: valida CNPJ (shared), recusa duplicado com `BusinessException(409 cnpj-already-registered)`, cria a empresa, a unidade "Principal" e o setor "Geral" padrão.
3. `CompanyDirectory.findName(companyId)` e `findSummary(...)` para outros módulos (API pública no pacote raiz).

## Testes

- [ ] CompanyServiceIT: cria empresa com exatamente 1 unidade e 1 setor padrão
- [ ] CompanyServiceIT: CNPJ duplicado → 409, nada criado
- [ ] RlsIT: com o contexto da empresa A, SELECT direto não vê a empresa B nem as unidades dela; sem contexto não vê nada; INSERT com company_id de outra empresa falha

## Critérios de pronto

- [ ] RF-02 atendido
- [ ] Isolamento no banco provado (RF-17, segunda barreira)
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

O `RlsIT` vira referência para as próximas tabelas com RLS.
