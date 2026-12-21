---
name: executar-task
description: Implementa uma tarefa de ./tasks/prd-[slug]/[n]_task.md seguindo o PRD, a techspec e as rules do projeto, com testes, e só marca como feita depois de rodar as verificações. Use quando o usuário pedir "execute a tarefa 3", "implemente a task", "próxima tarefa", "rode a onda 1" ou quiser seguir para a implementação depois de criar-tasks. Não use para criar PRD, techspec ou a lista de tarefas.
---

# Executar task

Implementa **uma** tarefa por sessão, com contexto limpo.

## Regras

- Trabalhe só no escopo da tarefa. Achou algo fora dele? Anote em **Notas** do `[n]_task.md` e siga.
- Se uma dependência da tarefa não estiver `feita` em `tasks.md`, pare e avise.
- Siga as rules do projeto (`AGENTS.md`/`CLAUDE.md` e os arquivos que ele referencia) e carregue as skills relacionadas (ex.: `react-frontend` para frontend).
- Teste junto com o código, nunca "depois".
- Nunca marque `feita` sem rodar os comandos de verificação e ver passar.
- Não faça commit, push nem migration em banco compartilhado sem o usuário pedir.

## Fluxo de trabalho

### 0. Checar o orçamento de uso
Siga a seção "Orçamento de uso" do `AGENTS.md`: chame `mcp__usage-meter__usage_status` e só comece se `canStartTask` for `true`. Se for `false`, não mude nada, informe o motivo e o `waitUntil`, e pare.

### 1. Carregar o contexto mínimo
Leia, nesta ordem: `[n]_task.md`, as seções da `techspec.md` que a tarefa cita e os `RF-xx` do `prd.md`. Não leia o projeto inteiro: leia os arquivos listados em **Arquivos** e os vizinhos que servirem de referência.

### 2. Marcar em andamento
Em `tasks.md`, mude o status da tarefa para `em andamento`.

### 3. Implementar
Siga os **Passos**. Escreva os testes da seção **Testes** junto com o código.

### 4. Verificar
Rode os comandos dos **Critérios de pronto** (testes, lint, typecheck, build). Se algo falhar, corrija e rode de novo. Depois de 3 tentativas sem sucesso no mesmo erro, pare e explique o bloqueio.

### 5. Concluir e reportar
- Marque os itens dos critérios de pronto no `[n]_task.md` e mude o status para `feita` em `tasks.md`.
- Responda com: o que mudou (arquivos), o resultado das verificações e qualquer nota para as próximas tarefas.
