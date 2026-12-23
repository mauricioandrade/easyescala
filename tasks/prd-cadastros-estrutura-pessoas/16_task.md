# Tarefa 16: Frontend: detalhe do funcionário

| Campo | Valor |
|---|---|
| Depende de | 11, 15 |
| Paralelizável | não |
| Requisitos | RF-12 a RF-18, RF-28, RF-29 |
| Techspec | seção 6 |

## Objetivo

O detalhe mostra dados, avisos, histórico e acesso ao app, com as ações de transferir, desligar, readmitir e convidar.

## Arquivos

- **Criar:**
  - frontend/src/views/EmployeeDetailView.tsx
  - frontend/src/views/EmployeeDetailView.test.tsx
  - frontend/src/components/employee/EmployeeHistory.tsx
  - frontend/src/components/employee/AppAccessCard.tsx
  - frontend/src/components/employee/TransferDialog.tsx
  - frontend/src/components/employee/DismissalDialog.tsx
  - frontend/src/components/employee/ReadmissionDialog.tsx
  - frontend/src/hooks/ (useEmployee, useTransferEmployee, useDismissEmployee, useReadmitEmployee, useEmployeeInvitation)
- **Alterar:**
  - frontend/src/services/employeeService.ts
  - frontend/src/AppRoutes.tsx
  - frontend/src/test/mocks/
- **Não tocar:** migrations já aplicadas (V1–V6), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Dados, situação (inclui "admissão futura" e "desligamento em dd/mm"), transferência pendente com cancelar, histórico de setores e vínculos.
3. Diálogos de transferir (setor + data), desligar (data; cancelar se futuro), readmitir (data + setor) com `If-Match`.
4. `AppAccessCard`: convidar/reenviar/cancelar; indisponível sem e-mail ou desligado, com a explicação.
5. `readOnly`: sem nenhuma ação, com aviso "transferência para o seu setor em dd/mm".
6. Mensagens 422 do servidor exibidas; 412 pede para recarregar.

## Testes

- [x] EmployeeDetailView: 4 estados; readOnly sem ações; ações chamam os services certos
- [x] Diálogos: validação de formato e erro do servidor
- [x] AppAccessCard: estados NONE/INVITED/ACTIVE/INACTIVE e botão indisponível sem e-mail

## Critérios de pronto

- [x] RF-12 a RF-18, RF-28 e RF-29 na tela
- [x] Comando de verificação passa: `cd frontend && npm test && npm run lint && npm run typecheck`
- [x] Revisão com `web-design-guidelines` sem problema grave
- [x] Commit na branch `feat/cadastros-estrutura-pessoas` (Conventional Commits)

## Notas

Arquivo grande: dividir em componentes pequenos (regras da skill `react-frontend`).

- Comandos com `If-Match` em `services/employeeCommandService.ts`; formulários dos diálogos via o hook genérico `useEmployeeCommandForm` (erros do servidor, inclusive 412, aparecem no alerta do diálogo). Cancelar transferência/desligamento e cancelar convite pedem confirmação.
- `AppAccess` ganhou `INACTIVE`; rótulos em `utils/appAccessLabels.ts`. `departmentSelectOptions` virou util compartilhado com o cadastro.
- `MyEmployeeField` virou `components/DetailField.tsx` (usado também no detalhe).
- Revisão `web-design-guidelines`: corrigidos confirmação no cancelar convite e quebra de texto longo nos campos; sem outros problemas graves. Títulos e botões seguem o padrão do projeto (português, sem Title Case).
- Corrigido teste instável de `EmployeeListView` (esperava a última requisição sem `waitFor`).
