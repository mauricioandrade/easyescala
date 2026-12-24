# Tarefa 26: Item do painel de problemas leva à célula

| Campo | Valor |
|---|---|
| Depende de | 25 |
| Paralelizável | não (altera o painel, como a 25) |
| Requisitos | RF-15; PRD §9 (Painel de problemas) |
| Techspec | seção 6 |

## Objetivo

Ao acionar um item do painel, por mouse ou teclado, a grade rola até a célula do problema e o foco vai para ela (bug 2 do `qa.md`).

## Arquivos

- **Criar:**
  - frontend/src/components/schedule/ViolationPanel.test.tsx
- **Alterar:**
  - frontend/src/utils/violationMessages.ts (o item guarda funcionário, turno e primeira data)
  - frontend/src/components/schedule/ViolationMessage.tsx, SeveritySection.tsx, ViolationSections.tsx, ViolationPanel.tsx, KnownViolations.tsx
  - frontend/src/components/schedule/ScheduleBoard.tsx, GridCell.tsx, CoverageCell.tsx
  - frontend/src/hooks/useGridSelection.ts
  - e2e/tests/escala.spec.ts
- **Não tocar:** migrations já aplicadas (V1–V16), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Cada item vira um botão com o mesmo texto quando o painel recebe a ação de ir à célula; sem ela continua texto (diálogo de publicar, recusa de edição e prévia da atribuição usam os mesmos componentes).
3. Problema de funcionário: ir à primeira data do mês na linha dele. Datas do mês anterior não têm célula: usar a primeira que está na grade.
4. Problema de cobertura ou de café (sem funcionário): ir à célula do dia na linha de cobertura do turno.
5. No rascunho, a célula vira também a célula ativa das setas. Na escala publicada, só rola e foca, sem liberar edição.
6. Respeitar a coluna de nomes e o cabeçalho fixos ao rolar, inclusive no celular.

## Testes

- [ ] ViolationPanel.test: clicar foca a célula; Enter no item também; cobertura foca a linha do turno; aviso que começa no mês anterior foca a primeira data do mês
- [ ] Escala publicada: foca e não abre o seletor
- [ ] PublishDialog.test: os itens continuam texto
- [ ] escala.spec.ts: o item de interjornada leva à célula do sábado

## Critérios de pronto

- [ ] Todos os itens do painel, inclusive os conhecidos, levam à célula
- [ ] Foco visível e nome acessível no botão
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test && cd ../e2e && npx playwright test`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Se faltar espaço na sessão, a parte dos conhecidos pode ficar por último, mas entra na mesma tarefa.
