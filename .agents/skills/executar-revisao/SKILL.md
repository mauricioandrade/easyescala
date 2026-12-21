---
name: executar-revisao
description: Revisa o código de uma funcionalidade pronta (o diff da branch) contra a techspec, as rules do projeto e boas práticas de segurança e qualidade, gerando um relatório com problemas classificados por severidade. Use quando o usuário pedir "revisão", "code review", "revise a branch", "revise antes do PR" ou depois de executar-qa aprovado. Não use para testar o comportamento (use executar-qa) nem para implementar (use executar-task).
---

# Executar revisão

Responde a outra pergunta: **o código está bom para entrar?** (o QA já disse se funciona).

## Regras

- Revise só o que mudou: `git diff [branch-base]...HEAD`.
- Cada problema tem **arquivo:linha**, **por que é um problema** e **sugestão**.
- Severidade: **crítico** (bug, falha de segurança, perda de dados), **importante** (viola rule ou techspec, falta teste), **sugestão** (legibilidade, nome).
- Não reescreva o código durante a revisão. Corrija só se o usuário pedir, depois do relatório.
- Elogie pouco e com precisão; o valor está nos problemas reais, não em volume.

## Fluxo de trabalho

### 1. Contexto
Leia `techspec.md`, `qa.md` (se existir) e as rules do projeto.

### 2. Revisar o diff
Confira, nesta ordem:
1. **Correção**: a lógica faz o que a techspec diz? Casos de borda? Erros tratados?
2. **Segurança**: validação de entrada, autorização, dados sensíveis em log, SQL/HTML injection, segredos no código.
3. **Aderência**: rules do projeto, estrutura de pastas, padrões de código vizinho.
4. **Testes**: cobrem as regras de negócio e os erros? Testam comportamento, não implementação?
5. **Manutenção**: duplicação, nomes, código morto, complexidade.

Se o harness tiver subagents, uma revisão por área (backend, frontend) em paralelo funciona bem.

### 3. Relatório
Grave `./tasks/prd-[slug]/revisao.md` com uma tabela por severidade (arquivo:linha, problema, sugestão) e um veredito: **pronto para PR** ou **precisa de ajustes**.

Responda com o veredito e a contagem por severidade. Pergunte se o usuário quer que você corrija os itens críticos e importantes.
