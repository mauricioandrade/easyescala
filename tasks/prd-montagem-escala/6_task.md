# Tarefa 6: scheduling: cobertura mínima por setor

| Campo | Valor |
|---|---|
| Depende de | 4 |
| Paralelizável | sim (com 5, 8, 17) |
| Requisitos | RF-09, RF-36, RF-37 |
| Techspec | seções 4 e 5 (Configuração) |

## Objetivo

Admin define a cobertura mínima de cada setor por turno e tipo de dia; o gestor vê a dos seus setores.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/scheduling/domain/ (CoverageRequirement, DayType)
  - backend/src/main/java/br/com/easyescala/scheduling/application/ (ManageCoverageUseCase, CoverageRepositoryPort, DepartmentPort, serviço)
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/CoverageControllerV1.java
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/out/company/DepartmentAdapter.java
  - backend/src/test/java/br/com/easyescala/scheduling/CoverageIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/out/persistence/
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `GET/PUT /api/v1/coverage-requirements?departmentId=` (lista completa, `ETag`).
2. `DepartmentPort` (via `DepartmentDirectory`): setor ativo da empresa e unidade dele; setor fora do escopo do gestor → 404.
3. `DayType.of(date, holidays)`: feriado > domingo > sábado > dia útil.

## Testes

- [ ] CoverageIT: salvar e ler; turno arquivado → 422; setor de outra empresa → 404; gestor lê o seu setor, não lê outro, não escreve

## Critérios de pronto

- [ ] RF-09 atendido
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

`DayType` será usado pelas regras e pelo gerador; mantenha-o no domínio, sem depender de feriados reais.
