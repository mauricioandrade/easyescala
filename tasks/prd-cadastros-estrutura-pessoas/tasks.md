# Tasks: Cadastros de estrutura e pessoas

PRD: `prd.md` · Techspec: `techspec.md`

| # | Tarefa | Depende de | Paralelizável | Status |
|---|---|---|---|---|
| 1 | shared: CPF e AccessScope com setores | — | sim (com 2) | pendente |
| 2 | company: V7, LaborPolicyProvider, DepartmentDirectory e porta DepartmentUsage | — | sim (com 1) | pendente |
| 3 | company: CRUD e arquivamento de unidades e setores | 2 | sim (com 4) | pendente |
| 4 | identity: V8, convite de gestor, escopo na requisição e limpeza ao arquivar setor | 1, 2 | sim (com 3) | pendente |
| 5 | identity: gestores (lista com setores, editar setores) e regras por papel | 4 | sim (com 6) | pendente |
| 6 | workforce: V9, entidades, estado derivado, cadastro e consulta com escopo, aviso de jornada | 1, 2, 4 | sim (com 5) | pendente |
| 7 | workforce: lista, busca, edição com ETag e sugestão de cargos | 6 | sim (com 8) | pendente |
| 8 | workforce: limite do plano, contador real e contagem na assinatura | 6 | sim (com 7) | pendente |
| 9 | workforce: transferências | 7 | sim (com 12) | pendente |
| 10 | workforce + identity: desligamento, readmissão e job de acesso | 8, 9 | não | pendente |
| 11 | workforce + identity: convite de funcionário, aceite e Meus dados | 10 | não | pendente |
| 12 | Frontend: base de papéis, ETag, limite e tipos da API | 5, 8 | sim (com 9) | pendente |
| 13 | Frontend: tela de Estrutura | 3, 12 | sim (com 14 e 15) | pendente |
| 14 | Frontend: tela de Gestores | 5, 12 | sim (com 13 e 15) | pendente |
| 15 | Frontend: lista, cadastro e edição de funcionário | 7, 12 | sim (com 13 e 14) | pendente |
| 16 | Frontend: detalhe do funcionário | 11, 15 | não | pendente |
| 17 | Frontend: Meus dados | 11, 12 | sim (com 16) | pendente |
| 18 | E2E do fluxo principal | 13, 14, 15, 16, 17 | não | pendente |

Status possíveis: pendente · em andamento · feita · bloqueada

## Ondas de execução

- **Onda 1:** 1, 2 (em paralelo)
- **Onda 2:** 3, 4 (em paralelo)
- **Onda 3:** 5, 6 (em paralelo)
- **Onda 4:** 7, 8 (em paralelo)
- **Onda 5:** 9, 12 (em paralelo)
- **Onda 6:** 10, 13, 14, 15 (em paralelo)
- **Onda 7:** 11
- **Onda 8:** 16, 17 (em paralelo)
- **Onda 9:** 18 (E2E do fluxo principal)

Migrations novas: V7 (tarefa 2), V8 (tarefa 4), V9 (tarefa 6). Só arquivos: o usuário aplica no banco local antes do E2E.
