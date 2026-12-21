# Tarefa 11: Membros: listar, desativar e reativar admins

| Campo | Valor |
|---|---|
| Depende de | 8 |
| Paralelizável | sim (com 9 e 13) |
| Requisitos | RF-08, RF-09, RF-17 |
| Techspec | seção 5 (admin) |

## Objetivo

O admin da empresa lista os admins e desativa ou reativa outro admin; a desativação cancela os convites pendentes dele e derruba a sessão na hora; o último admin ativo nunca é desativado.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/identity/web/v1/ (MemberControllerV1, MemberV1, UpdateMemberRequestV1)
  - backend/src/main/java/br/com/easyescala/identity/service/MemberService.java
  - backend/src/test/java/br/com/easyescala/identity/ (MemberDeactivationIT, MemberIsolationIT)
- **Alterar:** —
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. `GET /members?role=&status=` paginado (filtrado pela empresa do contexto).
2. `PATCH /members/{id}`: `422 last-active-admin`, `422 cannot-deactivate-self`; ao desativar, cancela os convites pendentes da pessoa na empresa e encerra as sessões cuja empresa ativa é esta; auditoria.

## Testes

- [ ] MemberDeactivationIT: desativado com sessão aberta recebe 401 na próxima requisição; último admin → 422; a si mesmo → 422; reativar devolve o acesso
- [ ] MemberIsolationIT: admin da A não lista nem altera membro da B (404)

## Critérios de pronto

- [ ] RF-08 e RF-09 atendidos
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

O `ActiveMembershipFilter` (tarefa 7) já garante a derrubada; o encerramento das sessões é reforço.
