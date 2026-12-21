# Modelo 1: `tasks.md` (índice)

```markdown
# Tasks: [Nome da funcionalidade]

PRD: `prd.md` · Techspec: `techspec.md`

| # | Tarefa | Depende de | Paralelizável | Status |
|---|---|---|---|---|
| 1 | [título curto] | — | sim | pendente |
| 2 | [título curto] | 1 | não | pendente |

Status possíveis: pendente · em andamento · feita · bloqueada

## Ondas de execução

- **Onda 1:** 1, 3 (em paralelo)
- **Onda 2:** 2, 4 (em paralelo, depois da onda 1)
- **Onda 3:** 5 (E2E do fluxo principal)
```

# Modelo 2: `[n]_task.md` (uma por tarefa)

```markdown
# Tarefa [n]: [título]

| Campo | Valor |
|---|---|
| Depende de | [números ou —] |
| Paralelizável | sim / não |
| Requisitos | RF-01, RF-02 |
| Techspec | seções 4 e 5 |

## Objetivo

[1 a 2 frases: o que existe ao final desta tarefa.]

## Arquivos

- **Criar:** [caminhos]
- **Alterar:** [caminhos]
- **Não tocar:** [caminhos sensíveis, se houver]

## Passos

1. [passo concreto]
2. [passo concreto]

## Testes

- [ ] [teste unitário: cenário]
- [ ] [teste de integração: cenário]

## Critérios de pronto

- [ ] [comportamento verificável, ligado ao critério de aceitação do PRD]
- [ ] Comando de verificação passa: `[ex.: ./mvnw verify]`
- [ ] Lint e typecheck sem erros

## Notas

[Armadilhas, referências de código parecido, decisões da techspec que se aplicam.]
```
