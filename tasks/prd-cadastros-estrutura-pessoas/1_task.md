# Tarefa 1: shared: CPF e AccessScope com setores

| Campo | Valor |
|---|---|
| Depende de | — |
| Paralelizável | sim (com 2) |
| Requisitos | RF-07, RF-26 (base) |
| Techspec | seções 3 (Escopo de acesso), 7, 8 |

## Objetivo

Existe validação e máscara de CPF reutilizável e o `AccessScope` sabe dizer se um setor está no escopo do usuário.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/shared/cpf/CpfValidator.java
  - backend/src/main/java/br/com/easyescala/shared/cpf/ValidCpf.java
  - backend/src/main/java/br/com/easyescala/shared/cpf/ValidCpfConstraint.java
  - backend/src/main/java/br/com/easyescala/shared/privacy/CpfMasker.java
  - backend/src/test/java/br/com/easyescala/shared/cpf/CpfValidatorTest.java
  - backend/src/test/java/br/com/easyescala/shared/privacy/CpfMaskerTest.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/shared/tenant/AccessScope.java
  - backend/src/test/java/br/com/easyescala/shared/tenant/AccessScopeTest.java
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. `CpfValidator.isValid` (11 dígitos, dígitos verificadores, recusa sequências repetidas como 111.111.111-11) e `normalize` (só dígitos), seguindo `shared/cnpj/CnpjValidator`.
2. `@ValidCpf` para os DTOs, como `@ValidCnpj`.
3. `CpfMasker.mask` → `***.456.789-**`; nunca devolve o CPF completo.
4. `AccessScope`: `allDepartments()` (true para `COMPANY_ADMIN`), `canAccessDepartment(UUID)`, fábrica `manager(userId, companyId, departmentIds)`. Sem quebrar os construtores atuais.

## Testes

- [ ] CpfValidatorTest: válidos com e sem máscara, DV inválido, tamanho errado, sequência repetida, nulo/vazio
- [ ] CpfMaskerTest: máscara correta, entrada com pontuação, entrada inválida não vaza dígitos
- [ ] AccessScopeTest: admin acessa qualquer setor; gestor só os seus; funcionário nenhum

## Critérios de pronto

- [ ] RF-07 (parte de validação) pronto para o workforce
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Primeira tarefa da branch `feat/cadastros-estrutura-pessoas` (já criada a partir da `main`). Nunca logar CPF (domain §6).
