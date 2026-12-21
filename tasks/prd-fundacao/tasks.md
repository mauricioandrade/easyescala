# Tasks: Fundação (empresas, acesso e período de teste)

PRD: `prd.md` · Techspec: `techspec.md`

| # | Tarefa | Depende de | Paralelizável | Status |
|---|---|---|---|---|
| 1 | Esqueleto do backend e infraestrutura local | — | sim | pendente |
| 2 | Esqueleto do frontend PWA | — | sim | pendente |
| 3 | Módulo shared: tenant, RLS na conexão, erros, tempo, CNPJ, tokens e auditoria | 1 | não | pendente |
| 4 | Módulo company: empresa, unidade e setor padrão, e RLS provado | 3 | sim (com 5) | pendente |
| 5 | Módulo notification: envio de e-mail e avisos no app | 3 | sim (com 4 e 6) | pendente |
| 6 | Módulo identity: dados, política de senha e bootstrap do platform admin | 3, 4 | sim (com 5) | pendente |
| 7 | Segurança e sessão: login, logout, sessão, empresa ativa, troca de senha, bloqueio e rate limit | 4, 6 | não | pendente |
| 8 | Convites do admin da empresa e envio por e-mail | 5, 7 | sim (com 10 e 12) | pendente |
| 9 | Aceite público do convite e termos de uso | 8 | sim (com 11 e 13) | pendente |
| 10 | Esqueci a senha | 5, 7 | sim (com 8 e 12) | pendente |
| 11 | Membros: listar, desativar e reativar admins | 8 | sim (com 9 e 13) | pendente |
| 12 | Módulo billing: assinatura, histórico e barreira de somente leitura | 4, 7 | sim (com 8 e 10) | pendente |
| 13 | Job do período de teste e endpoints de avisos | 5, 12 | sim (com 9 e 11) | pendente |
| 14 | Módulo platform: empresas e assinaturas | 4, 8, 12 | sim (com 15) | pendente |
| 15 | Frontend: login, escolha de empresa, layout e senha | 2, 7, 10 | sim (com 14) | pendente |
| 16 | Frontend: aceite de convite e termos | 9, 15 | não | pendente |
| 17 | Frontend: área do admin (membros, convites, faixa do teste e avisos) | 11, 13, 16 | não | pendente |
| 18 | Frontend: área da plataforma | 14, 17 | não | pendente |
| 19 | E2E do fluxo principal | 15, 16, 17, 18 | não | pendente |

Status possíveis: pendente · em andamento · feita · bloqueada

## Ondas de execução

- **Onda 1:** 1, 2 (em paralelo)
- **Onda 2:** 3
- **Onda 3:** 4, 5 (em paralelo)
- **Onda 4:** 6 (5 pode seguir em paralelo)
- **Onda 5:** 7
- **Onda 6:** 8, 10, 12 (em paralelo)
- **Onda 7:** 9, 11, 13 (em paralelo)
- **Onda 8:** 14, 15 (em paralelo)
- **Onda 9:** 16
- **Onda 10:** 17
- **Onda 11:** 18
- **Onda 12:** 19 (E2E do fluxo principal)

Execução combinada: em sequência, nesta ordem, um commit por tarefa, com pausa para revisão ao fim de cada onda.
