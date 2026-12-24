# Tarefa 27: Campo "Turno do modelo" dentro da caixa do diálogo

| Campo | Valor |
|---|---|
| Depende de | 24 |
| Paralelizável | sim (com 25) |
| Requisitos | RF-05 |
| Techspec | seção 6 |

## Objetivo

No diálogo "Novo padrão", o campo "Turno do modelo" respeita a largura da caixa com turno de nome comprido (bug 3 do `qa.md`).

## Arquivos

- **Criar:** —
- **Alterar:**
  - frontend/src/components/schedule-setup/LabeledSelect.tsx
  - frontend/src/components/schedule-setup/PatternTemplatePicker.tsx (se precisar)
- **Não tocar:** migrations já aplicadas (V1–V16), `.env`

## Passos

1. Carregar a skill `react-frontend`.
2. Deixar a coluna e o `select` encolherem (`min-w-0`, `w-full`) em vez de crescer com a opção mais longa.
3. Conferir as outras telas que usam `LabeledSelect`.

## Testes

- [x] PatternEditor.test e PatternsPanel.test continuam verdes
- [x] Conferência no navegador em 1280 px e 390 px com o turno "NN · Noite sem intervalo" (o jsdom não mede largura); anotar o resultado nas notas

## Critérios de pronto

- [x] Nenhum campo passa da borda do diálogo nas duas larguras
- [x] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Só estilo: não mudar o comportamento do campo.

Conferência no navegador (Playwright, turno "NN · Noite sem intervalo"): antes, o campo passava da caixa em 1280 px e em 390 px; depois, nenhum campo passa nas duas larguras. O mesmo ajuste corrigiu o campo "Setor" da aba Cobertura em 390 px com nome de setor comprido. A aba Feriados continua igual. A tela Escala também usa o campo e não foi medida aqui.
