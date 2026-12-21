# Tarefa 18: Frontend: área da plataforma

| Campo | Valor |
|---|---|
| Depende de | 14, 17 |
| Paralelizável | não |
| Requisitos | RF-01, RF-18, RF-19, RF-20 |
| Techspec | seção 6 |

## Objetivo

O platform admin lista, busca e filtra empresas, cadastra uma empresa com o primeiro admin, e no detalhe edita a assinatura, vê o histórico e reenvia o convite.

## Arquivos

- **Criar:**
  - frontend/src/services/platformCompanyService.ts + teste
  - frontend/src/hooks/ (usePlatformCompanies, usePlatformCompany, useCreateCompany, useUpdateSubscription) + testes
  - frontend/src/views/ (PlatformCompanyListView, PlatformCompanyCreateView, PlatformCompanyDetailView) + testes
  - frontend/src/utils/formatCnpj.ts + teste
- **Alterar:**
  - frontend/src/App.tsx
  - frontend/src/types/api.ts (regenerado)
- **Não tocar:** migrations já existentes (crie uma nova), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Lista com filtro de status, busca e paginação; vazio com "Cadastrar a primeira empresa".
3. Cadastro: dados da empresa (CNPJ com máscara, aceitando alfanumérico), plano, limite, dias de teste (30), admin; erros 400/409 nos campos.
4. Detalhe: edição da assinatura enviando `If-Match` com o `ETag`; 412 mostra "os dados mudaram, recarregue"; nota obrigatória; histórico paginado; reenviar convite.

## Testes

- [ ] Lista: 4 estados, filtro e busca
- [ ] Cadastro: validação, 409 no campo CNPJ, sucesso redireciona ao detalhe
- [ ] Detalhe: edição com If-Match, 412, histórico
- [ ] formatCnpj: numérico e alfanumérico

## Critérios de pronto

- [ ] RF-01, RF-18, RF-19 e RF-20 atendidos na interface
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

—
