---
name: executar-qa
description: Valida uma funcionalidade pronta contra o PRD: roda todas as verificações automáticas, testa o fluxo principal no navegador (E2E) e confere cada critério de aceitação, gerando um relatório de QA. Use quando o usuário pedir "QA", "testar a feature", "validar contra o PRD", "conferir critérios de aceitação" ou quando todas as tarefas de ./tasks/prd-[slug]/tasks.md estiverem feitas. Não use para implementar tarefas (use executar-task) nem para revisar o código (use executar-revisao).
---

# Executar QA

Responde a uma pergunta: **o que foi pedido no PRD funciona?**

## Regras

- O PRD é a referência, não o código. Cada critério de aceitação recebe **passou**, **falhou** ou **não testável** (com motivo).
- Não corrija nada durante o QA. Bugs viram itens do relatório (e, se o usuário pedir, novas tarefas).
- Teste o caminho feliz **e** os caminhos alternativos e de erro descritos no PRD.
- Confira os estados de tela (carregando, vazio, erro) e o básico de acessibilidade (teclado, labels, foco).
- Evidência sempre: comando executado, saída, ou captura de tela.

## Fluxo de trabalho

### 1. Conferir as tarefas
Em `./tasks/prd-[slug]/tasks.md`, todas devem estar `feita`. Se não, avise e pergunte se segue mesmo assim.

### 2. Verificações automáticas
Rode a suíte completa do projeto (testes, lint, typecheck, build) e anote o resultado.

### 3. Testar no navegador
Suba a aplicação e percorra cada **fluxo principal** do PRD como um usuário. Use o Playwright (testes E2E do projeto, ou o MCP/CLI do Playwright se o harness tiver) e guarde capturas dos passos importantes.

### 4. Critérios de aceitação
Para cada `RF-xx` do PRD, execute os critérios Dado/Quando/Então e registre o resultado com evidência.

### 5. Relatório
Grave `./tasks/prd-[slug]/qa.md`:

```markdown
# QA: [Nome da funcionalidade]

Data: AAAA-MM-DD · Resultado: APROVADO / REPROVADO

## Verificações automáticas
| Comando | Resultado |
|---|---|

## Critérios de aceitação
| Requisito | Critério | Resultado | Evidência |
|---|---|---|---|

## Bugs encontrados
| # | Descrição | Passos para reproduzir | Severidade |
|---|---|---|---|

## Observações de UX e acessibilidade
```

Responda com o resultado (aprovado ou reprovado), o número de bugs e o próximo passo: corrigir os bugs (novas tarefas) ou `executar-revisao`.
