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

- [ ] PatternEditor.test e PatternsPanel.test continuam verdes
- [ ] Conferência no navegador em 1280 px e 390 px com o turno "NN · Noite sem intervalo" (o jsdom não mede largura); anotar o resultado nas notas

## Critérios de pronto

- [ ] Nenhum campo passa da borda do diálogo nas duas larguras
- [ ] Comando de verificação passa: `cd frontend && npm run lint && npm run typecheck && npm test`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Só estilo: não mudar o comportamento do campo.
