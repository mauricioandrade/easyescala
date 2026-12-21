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

- [x] Lista: 4 estados, filtro e busca
- [x] Cadastro: validação, 409 no campo CNPJ, sucesso redireciona ao detalhe
- [x] Detalhe: edição com If-Match, 412, histórico
- [x] formatCnpj: numérico e alfanumérico

## Critérios de pronto

- [x] RF-01, RF-18, RF-19 e RF-20 atendidos na interface
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

- Rotas: `/plataforma` (lista), `/plataforma/empresas/nova` (cadastro) e `/plataforma/empresas/:companyId` (detalhe), todas dentro do `RequirePlatformAdmin`. Ficam no `AppRoutes.tsx`; o `App.tsx` não mudou.
- `types/api.ts` não precisou ser gerado de novo: o arquivo gerado na tarefa 15 já tinha os endpoints da plataforma (tarefa 14). Os tipos de `types/platform.ts` deixam obrigatórios os campos que o backend sempre devolve.
- O filtro e a página da lista ficam na URL (`?status=&q=&page=`), então voltar do detalhe mantém o filtro.
- CNPJ: a máscara aceita letras nas 12 primeiras posições (CNPJ alfanumérico) e manda só os 14 caracteres. O frontend checa só o formato; o dígito verificador fica com o backend (`invalid-cnpj` e `cnpj-already-registered` aparecem no campo). Os erros 400 de validação vão para o campo pelo nome (`admin.email` etc.).
- A edição da assinatura manda todos os campos com `If-Match`; o backend só grava e registra no histórico o que mudou. Com 412, aparece "os dados mudaram" e o botão "Recarregar"; o formulário é recriado com o novo `ETag`.
- O plano é texto livre, como no backend (o PRD não traz lista de planos).
- Novos componentes genéricos: `SelectField` e `TextAreaField`; o `TextField` passou a aceitar `number`/`date` e `inputMode`.
- Fora do escopo: a busca da lista não é feita a cada tecla (há o botão "Filtrar"), para não disparar uma consulta por letra.
