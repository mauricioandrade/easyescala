---
name: criar-techspec
description: Cria a especificação técnica (techspec) de uma funcionalidade a partir de um PRD aprovado, analisando o código do projeto antes de decidir. Use quando o usuário pedir "techspec", "especificação técnica", "design", "arquitetura da feature", "como vamos implementar o PRD" ou quiser seguir para a segunda etapa do fluxo prd -> techspec -> tasks. Não use para levantar requisitos de negócio (use criar-prd) nem para quebrar em tarefas (use criar-tasks).
---

# Criar techspec

A techspec diz **como** implementar o que o PRD pede. Ela é a entrada de `criar-tasks`.

```text
criar-prd  →  criar-techspec  →  criar-tasks  →  executar-task  →  executar-qa  →  executar-revisao
```

## Regras

- Sem PRD, sem techspec. Se `./tasks/prd-[slug]/prd.md` não existir, pare e sugira `criar-prd`.
- Toda decisão técnica tem um **porquê** e, quando houver, a **alternativa descartada**.
- Siga os padrões que já existem no projeto (rules em `AGENTS.md`/`CLAUDE.md`, `.agents/rules/`, código vizinho). Padrão novo só com justificativa.
- Não adicione dependência nova sem listar em **Dependências** e perguntar ao usuário.
- Cada requisito funcional do PRD (`RF-xx`) precisa aparecer na seção **Rastreabilidade**.
- Não escreva código de produção. Assinaturas, contratos e esquemas, sim.

## Fluxo de trabalho

### 1. Ler o PRD
Leia `./tasks/prd-[slug]/prd.md` inteiro. Se houver **Questões em aberto** que bloqueiam decisões técnicas, pergunte ao usuário antes de seguir.

### 2. Analisar o código
Antes de decidir, entenda o projeto. Se o harness tiver subagents, delegue a exploração para não encher o contexto principal (peça só um resumo):
- arquitetura e pastas (backend e frontend);
- módulos que a funcionalidade vai tocar e código parecido que já existe;
- padrões de teste, migrations, tratamento de erro e autenticação;
- comandos de build, lint e teste.

### 3. Esclarecer decisões
Use **AskUserQuestion** (até 4 perguntas por vez, com a sua recomendação como primeira opção) só para decisões que o código e o PRD não resolvem. Sem a ferramenta, pergunte no chat.

### 4. Redigir
Leia [references/TEMPLATE.md](references/TEMPLATE.md) **na íntegra** e siga a estrutura **exatamente**. Seção sem conteúdo fica com "Não se aplica" e o motivo.

### 5. Revisar com o usuário
Mostre: decisões principais, arquivos novos e alterados, riscos. Ajuste antes de salvar.

### 6. Salvar e reportar
Grave em `./tasks/prd-[slug]/techspec.md` (pergunte antes de sobrescrever). Responda com o caminho, um resumo de uma linha e o próximo passo: `criar-tasks`.
