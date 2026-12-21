# Tarefa 14: Módulo platform: empresas e assinaturas

| Campo | Valor |
|---|---|
| Depende de | 4, 8, 12 |
| Paralelizável | sim (com 15) |
| Requisitos | RF-01, RF-18, RF-19, RF-20, RF-17 |
| Techspec | seções 3, 5 (platform), 12 |

## Objetivo

O platform admin cria uma empresa com o primeiro admin numa única transação, lista e detalha as empresas, edita a assinatura com `If-Match` e histórico, e reenvia o convite do primeiro admin.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/platform/service/ (CompanyOnboardingService, PlatformCompanyQueryService)
  - backend/src/main/java/br/com/easyescala/platform/web/v1/ (PlatformCompanyControllerV1, CreateCompanyRequestV1, CompanySummaryV1, CompanyDetailV1, UpdateSubscriptionRequestV1, SubscriptionChangeV1)
  - backend/src/test/java/br/com/easyescala/platform/ (PlatformCompanyIT, SubscriptionAdminIT, PlatformAccessIT)
- **Alterar:** —
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. Onboarding (`@Transactional`): `CompanyService.create` + `SubscriptionService.startTrial` + `InvitationService.invite(..., COMPANY_ADMIN)`; 201 com `Location`.
2. Lista com filtro `status`, busca `q` (razão social, nome fantasia, CNPJ) e paginação; compõe empresa + assinatura + status do convite do primeiro admin + `ActiveEmployeeCounter`.
3. Detalhe com `ETag` = versão da assinatura; PATCH exige `If-Match` (428 sem, 412 velho) e `note`.
4. Histórico paginado; reenvio do convite do primeiro admin (422 se não estiver pendente).

## Testes

- [x] PlatformCompanyIT: cria (empresa TRIAL, unidade/setor padrão, convite enviado); CNPJ inválido 400 e duplicado 409 sem criar nada; lista filtrada por status e por busca; reenvio
- [x] SubscriptionAdminIT: PATCH com If-Match certo → 200 + histórico; sem If-Match → 428; velho → 412; sem note → 400
- [x] PlatformAccessIT: admin de empresa em qualquer `/platform/**` → 403; sem login → 401

## Critérios de pronto

- [x] RF-01, RF-18, RF-19 e RF-20 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

É a única orquestração entre módulos com escrita síncrona; tudo ou nada.

- O controller foi dividido em `PlatformCompanyControllerV1` (lista, cria, detalhe) e `PlatformSubscriptionControllerV1` (PATCH, histórico, reenvio) para respeitar o limite de 100 linhas; os testes também: `PlatformCompanyIT`, `PlatformCompanyListIT`, `PlatformAdminInvitationIT`.
- APIs públicas novas: `company.CompanyDirectory.search` + `CompanySearch`; `billing.SubscriptionDirectory` (lote e filtro por status); `identity.FirstAdminInvitations` + `AdminInvitation` (status como texto, porque `InvitationStatus` fica em `identity.data`) e `identity.UserDirectory` (nome do autor no histórico).
- "Convite do primeiro admin" = o convite mais antigo da empresa. O reenvio de convite vencido ainda `PENDING` é aceito (gera link novo).
- `SubscriptionChangeV1` traz `changedByName` além de `changedBy` (campo adicional, para a tela da tarefa 18).
- Sem nova migration.
- Fora do escopo, anotado: `SubscriptionService` (128 linhas) já passava de 100 linhas antes desta tarefa; extraí só o `toView` para `SubscriptionViews`. Linhas > 120 caracteres pré-existentes em `SubscriptionService`, `CompanyDirectory.findName` e `InvitationRepository`. As rotas usam `/api/v1/...` fixo como o resto do projeto, não o `/api/{version}` nativo do `api.md` §2.
