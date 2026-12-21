---
name: criar-prd
description: Cria um PRD (documento de requisitos de produto) para uma nova funcionalidade ou produto, entrevistando o usuário antes de escrever. Use sempre que o usuário pedir um "PRD", "documento de requisitos", quiser definir requisitos, escopo, objetivos ou histórias de usuário de algo novo, ou disser "quero começar uma feature" / "vamos especificar isso". É a primeira etapa do fluxo prd -> techspec -> tasks. Não use para especificação técnica (use criar-techspec) nem para quebrar requisitos em tarefas (use criar-tasks).
---

# Criar PRD

O PRD descreve **o quê** e **por quê**, nunca **como**. Ele é a entrada das próximas etapas do fluxo:

```text
criar-prd  →  criar-techspec  →  criar-tasks  →  implementação
(o quê/por quê)  (como)           (em que ordem)
```

## Regras

- Não escreva nada antes de esclarecer (passo 1). Um PRD com requisitos inventados é pior que nenhum.
- Não invente números, prazos, usuários ou regras. O que o usuário não souber vai para **Questões em aberto**.
- Nada de detalhe técnico (framework, tabela, endpoint, biblioteca). Se aparecer, anote em **Notas para a techspec**.
- Escreva no idioma em que o usuário conversa.
- Cada requisito funcional deve ser **verificável**: alguém consegue dizer "passou" ou "não passou".

## Fluxo de trabalho

### 1. Contextualizar

Antes de perguntar, leia o que já existe para não perguntar o óbvio:
- `README`, `AGENTS.md`/`CLAUDE.md` e a estrutura do projeto;
- PRDs anteriores em `./tasks/prd-*/prd.md` (para manter o mesmo padrão e não duplicar uma funcionalidade).

### 2. Esclarecer

Pergunte ao usuário usando a ferramenta **AskUserQuestion** (no máximo 4 perguntas por vez, com opções quando fizer sentido). Se o harness não tiver essa ferramenta, pergunte em mensagens curtas, um bloco por vez. Cubra:

1. **Problema e metas**: que problema resolve, para quem, e como medir o sucesso (metas mensuráveis).
2. **Usuários e fluxos**: usuários principais, histórias de usuário e os fluxos principais.
3. **Funcionalidades centrais**: entradas, saídas e ações de cada uma.
4. **Escopo**: o que fica **fora** e as dependências (outros times, sistemas, dados).
5. **UI/UX e acessibilidade**: diretrizes visuais, telas existentes a seguir, requisitos de acessibilidade.

Pare de perguntar quando conseguir preencher todas as seções do template. Se o usuário responder "não sei", registre como questão em aberto e siga.

### 3. Redigir

Leia [references/TEMPLATE.md](references/TEMPLATE.md) **na íntegra** e siga sua estrutura **exatamente**: mesmas seções, mesma ordem. Seção sem conteúdo fica com "Não se aplica" e o motivo, nunca removida.

### 4. Revisar com o usuário

Mostre um resumo (problema, metas, requisitos funcionais, fora do escopo, questões em aberto) e pergunte se algo está errado ou faltando. Ajuste antes de salvar.

### 5. Salvar e reportar

- Grave em `./tasks/prd-[slug]/prd.md`, com `[slug]` em kebab-case a partir do nome da funcionalidade (ex.: `prd-cupom-de-desconto`).
- Se o arquivo já existir, pergunte antes de sobrescrever.
- Responda com o caminho e **um resumo de uma linha**, e sugira o próximo passo: `criar-techspec`.
