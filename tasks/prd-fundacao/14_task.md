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

- [ ] PlatformCompanyIT: cria (empresa TRIAL, unidade/setor padrão, convite enviado); CNPJ inválido 400 e duplicado 409 sem criar nada; lista filtrada por status e por busca; reenvio
- [ ] SubscriptionAdminIT: PATCH com If-Match certo → 200 + histórico; sem If-Match → 428; velho → 412; sem note → 400
- [ ] PlatformAccessIT: admin de empresa em qualquer `/platform/**` → 403; sem login → 401

## Critérios de pronto

- [ ] RF-01, RF-18, RF-19 e RF-20 atendidos
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

É a única orquestração entre módulos com escrita síncrona; tudo ou nada.
