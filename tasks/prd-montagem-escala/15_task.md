# Tarefa 15: scheduling: publicar e avisos conhecidos

| Campo | Valor |
|---|---|
| Depende de | 13 |
| Paralelizável | sim (com 14, 16, 21) |
| Requisitos | RF-34, RF-35 |
| Techspec | seções 3 (Publicação) e 5 |

## Objetivo

Admin e gestor publicam a escala confirmando os avisos graves e marcam avisos recorrentes como conhecidos.

## Arquivos

- **Criar:**
  - backend/src/main/java/br/com/easyescala/scheduling/application/ (PublishScheduleUseCase, KnownWarningsUseCase, KnownWarningRepositoryPort, serviços)
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/KnownWarningControllerV1.java
  - backend/src/test/java/br/com/easyescala/scheduling/SchedulePublishIT.java
  - backend/src/test/java/br/com/easyescala/scheduling/KnownWarningIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/in/web/v1/ScheduleControllerV1.java
  - backend/src/main/java/br/com/easyescala/scheduling/adapter/out/persistence/
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `POST .../publish` com `acknowledged` e `If-Match`: avisos graves não conhecidos fora da lista → `409 warnings-not-acknowledged`; publica com snapshot das violações (jsonb), autor e data; depois, `PATCH`/`regenerate` → `409 schedule-published`.
2. `GET/POST/DELETE /api/v1/known-warnings`: motivo de 10 a 500 caracteres; só `LEGAL_WARNING` (`422 not-a-legal-warning`); gestor só com funcionários do escopo (404).
3. Publicar `SchedulePublished` (sem ouvinte por enquanto).
4. Auditoria `schedule.published`, `known-warning.created/revoked`.

## Testes

- [x] SchedulePublishIT: 2 avisos graves sem confirmar → 409 com a lista; confirmando → publica e guarda os 2; publicada recusa PATCH; aviso conhecido não pede confirmação
- [x] KnownWarningIT: criar, desfazer, motivo curto → 400, gestor com funcionário de outro setor → 404, mês seguinte mostra recolhido

## Critérios de pronto

- [x] RF-34 e RF-35 atendidos
- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

A chave da violação é a `ViolationKey` da tarefa 8.
- Feito:
  - `409 warnings-not-acknowledged` devolve só os avisos graves que faltam confirmar. O snapshot guarda todas as violações do momento, inclusive as conhecidas e as de atenção.
  - `ScheduleOpener` junta setor, escala e mês; `openDraft` confere rascunho e versão para editar, regerar e publicar.
  - **Avisos conhecidos:** `GET` mostra só as pessoas do setor pedido, mesmo que o aviso inclua outras. O gestor só desfaz um aviso se todas as pessoas dele forem do seu escopo; o admin desfaz qualquer um. Até 200 funcionários por aviso.
  - `createdBy` e `publishedBy` são ids de usuário: o `scheduling` não depende do `identity`. Se a tela precisar do nome, é uma decisão à parte. (Decidido em 2026-12-24: a grade mostra o nome de quem publicou; `publishedBy` virou `{ id, name }`, pela porta `UserPort`.)
  - Evento `SchedulePublished` publicado, sem ouvinte.
