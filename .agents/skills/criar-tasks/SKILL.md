---
name: criar-tasks
description: Quebra um PRD e uma techspec aprovados em tarefas pequenas, independentes e verificáveis, cada uma com o seu arquivo. Use quando o usuário pedir "tasks", "tarefas", "quebrar em tarefas", "plano de implementação", "decompor a techspec" ou quiser seguir para a terceira etapa do fluxo prd -> techspec -> tasks. Não use para requisitos (use criar-prd) nem para decisões técnicas (use criar-techspec).
---

# Criar tasks

Transforma `prd.md` + `techspec.md` numa lista de tarefas que agentes conseguem executar **uma por sessão**, de preferência **em paralelo**.

## Regras

- Sem PRD **e** techspec, sem tasks. Se faltar um, pare e sugira a skill certa.
- Cada tarefa é **pequena**: cabe numa sessão com folga (como guia, até ~5 arquivos alterados).
- Cada tarefa é **verificável**: tem critérios de pronto e o comando que prova (testes, lint, build).
- Cada tarefa entrega **com testes**. Não existe "tarefa de testes" separada no fim.
- Declare **dependências** explicitamente. Tarefas sem dependência entre si e sem arquivos em comum são marcadas como **paralelizáveis**.
- A última tarefa é sempre o **E2E do fluxo principal** do PRD.
- Não invente escopo: toda tarefa aponta para um `RF-xx` do PRD ou uma seção da techspec.

## Fluxo de trabalho

### 1. Ler
Leia `./tasks/prd-[slug]/prd.md` e `./tasks/prd-[slug]/techspec.md` inteiros.

### 2. Propor a lista
Monte a lista em alto nível (título, dependências, paralelizável) e mostre ao usuário **antes** de detalhar. Ajuste a ordem e o tamanho com ele.

### 3. Detalhar
Leia [references/TEMPLATE.md](references/TEMPLATE.md) **na íntegra**. Ele tem dois modelos:
- `tasks.md`: o índice com todas as tarefas e o status;
- `[n]_task.md`: um arquivo por tarefa.

### 4. Salvar e reportar
Grave em `./tasks/prd-[slug]/tasks.md` e `./tasks/prd-[slug]/[n]_task.md` (ex.: `1_task.md`). Responda com o caminho, o número de tarefas, quais podem rodar em paralelo e o próximo passo: `executar-task`.
