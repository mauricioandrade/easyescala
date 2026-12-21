# AGENTS.md

## Visão geral
**EasyEscala**: SaaS multi-tenant de gestão de escala de trabalho para qualquer empresa que trabalhe com escala. O admin monta a escala mensal por setor, o sistema valida contra a lei vigente na data (EC 141/2026, Portaria MTE 2.041/2026, CLT) e **avisa sem impedir**; o funcionário vê a escala e envia atestado. Fora do escopo: registro de ponto e valores em R$.

- Visão do produto e decisões (fonte da verdade do negócio): [EasyEscala-visao.md](EasyEscala-visao.md)
- Specs por funcionalidade (fluxo SDD): `tasks/prd-[slug]/` (prd → techspec → tasks → qa → revisao)
- Cliente piloto: Posto Itobi (o método de escala dele é inegociável; visão §11.4)

## Stack e portas
| Parte | Tecnologia | Porta |
|---|---|---|
| Backend (API REST) | Java 25, Spring Boot 4, Spring Modulith, Maven (`mvnw`) | 8080 |
| Frontend (web, PWA) | React + TypeScript + Vite, Tailwind + shadcn/ui, TanStack Query, React Hook Form + Zod | 5173 |
| Banco | PostgreSQL + Flyway (Docker) | 5432 |
| Arquivos (atestados) | MinIO, S3-compatível (Docker) | 9000 (API), 9001 (console) |
| E-mail fake (dev) | Mailpit (Docker) | 1025 (SMTP), 8025 (web) |
| E2E | Playwright (TypeScript) | - |

Monolito modular: `identity`, `company`, `workforce`, `scheduling` (hexagonal), `absence`, `billing`, `notification`, `platform`, `shared`. Estrutura de pastas: [.agents/rules/folder-structure.md](.agents/rules/folder-structure.md).

## Comandos
- Subir infraestrutura: `cp .env.example .env` (uma vez) e `docker compose up -d`
- Backend: `cd backend && ./mvnw spring-boot:run`
- Testes backend (unidade + integração + cobertura): `cd backend && ./mvnw verify`
- Build backend: `cd backend && ./mvnw package`
- Frontend: `cd frontend && npm install && npm run dev`
- Testes frontend: `cd frontend && npm test`
- Lint e tipos (frontend): `cd frontend && npm run lint && npm run typecheck`
- Tipos da API no frontend: `cd frontend && npm run generate:api` (a partir do OpenAPI do backend)
- Testes E2E: `cd e2e && npm install && npx playwright install chromium` (uma vez) e `npx playwright test` (docker-compose, backend e frontend rodando; o login do platform admin vem de `EASYESCALA_BOOTSTRAP_ADMIN_*` no `.env`)

## Restrições
- NÃO aplique migrations (Flyway) no banco local nem rode o backend contra ele para isso: crie o arquivo e me peça que eu rodo. Testes com Testcontainers podem. Nunca edite uma migration já aplicada.
- Faça commits pequenos ao concluir cada etapa ou tarefa (Conventional Commits, em inglês: `feat(identity): ...`), numa branch de feature, nunca direto na `main`. NÃO faça push nem abra PR sem eu pedir.
- NÃO adicione dependências (Maven ou npm) sem perguntar.
- Use npm (nunca yarn ou pnpm).
- NÃO coloque limite legal (horas, repousos, intervalos) como constante no código: vem sempre de `LaborPolicyProvider`/`EffectiveRulesResolver` com vigência.
- NÃO leia o tenant (`companyId`) da URL ou do corpo: vem da sessão. Fora do escopo de acesso → 404.
- NÃO reimplemente regras trabalhistas no frontend: a validação vem sempre do backend.
- NÃO logue CPF completo, tokens, senhas nem dados de atestado.
- Decisão de produto que não está na visão nem no PRD: pergunte, não invente.

## Regras detalhadas (OBRIGATÓRIO)
Antes de começar uma tarefa, leia TODOS os arquivos da linha que corresponde a ela. Se a tarefa toca backend e frontend, leia as duas linhas.

| Tarefa | Leia antes |
|---|---|
| Qualquer código | [code-standards.md](.agents/rules/code-standards.md), [tests.md](.agents/rules/tests.md), [folder-structure.md](.agents/rules/folder-structure.md), [domain.md](.agents/rules/domain.md) |
| Backend Java | + [java.md](.agents/rules/java.md) |
| Endpoint HTTP (criar ou alterar) | + [java.md](.agents/rules/java.md), [api.md](.agents/rules/api.md) |
| Frontend React | + [javascript-typescript.md](.agents/rules/javascript-typescript.md), [tests-frontend.md](.agents/rules/tests-frontend.md) + **carregue a skill `react-frontend`** (veja abaixo) |
| Testes E2E | + [javascript-typescript.md](.agents/rules/javascript-typescript.md), [tests-frontend.md](.agents/rules/tests-frontend.md) |

### Frontend: skill `react-frontend` (OBRIGATÓRIO)
Toda implementação no frontend (criar, alterar, corrigir ou refatorar componente, view, hook, service, estilo ou teste em `frontend/`) começa carregando a skill `react-frontend`, ANTES de escrever código, mesmo que o pedido não fale em "React".
- Claude Code: `.claude/skills/react-frontend/SKILL.md` (ou `/react-frontend`).
- Codex / Antigravity: `.agents/skills/react-frontend/SKILL.md`.
- Se a skill não estiver disponível, leia o `SKILL.md` direto pelo caminho acima.
- Abra os exemplos de `references/` que a skill indicar para as regras que a tarefa usa.

Se duas regras conflitarem, vale a mais específica (ex.: a skill `react-frontend` vence `code-standards.md`; `domain.md` e `api.md` §7 vencem os exemplos genéricos). Na dúvida, pergunte.
Antes de dizer que terminou: rode os testes e, no frontend, o lint e o typecheck.

## Fluxo de trabalho: Spec-Driven Development
Cada funcionalidade segue as skills, nesta ordem, uma etapa por sessão:
`criar-prd` → `criar-techspec` → `criar-tasks` → `executar-task` (uma tarefa por sessão) → `executar-qa` → `executar-revisao`.
Os artefatos ficam em `tasks/prd-[slug]/`. A entrada do PRD é a [visão](EasyEscala-visao.md).

## Orçamento de uso: antes de cada tarefa (OBRIGATÓRIO)
Uma tarefa só começa se der para terminá-la dentro dos limites do plano.
1. Antes de `executar-task` (e de cada tarefa de uma onda), chame a ferramenta `mcp__usage-meter__usage_status` (mod `usage-meter` do Claude Code).
2. `canStartTask: true` → pode começar.
3. `canStartTask: false` (limite de 5 h ≥ 80% ou semanal ≥ 90%) → NÃO comece. Deixe a tarefa como `pendente`, informe o motivo e o horário de `waitUntil`, e pare. Se a sessão estiver num `/loop`, agende a retomada para depois do reset.
4. Uma tarefa já começada é terminada até um estado verde (testes passando + commit); nunca pare no meio com o build quebrado.
5. Sem a ferramenta (outro harness ou sessão sem o mod): siga sem a checagem e avise isso no relatório.

## Skills do projeto
Ficam em `.agents/skills/` (Codex/Antigravity); `.claude/skills/` tem links para elas (Claude Code):
- `react-frontend`: regras e exemplos de React. Obrigatória em toda implementação no frontend.
- `criar-prd`, `criar-techspec`, `criar-tasks`, `executar-task`, `executar-qa`, `executar-revisao`: fluxo SDD acima.
- `caveman`: respostas curtas para economizar tokens (externa, versão em `skills-lock.json`).
- `frontend-design` (Anthropic): direção visual, tipografia e paleta ao criar ou redesenhar telas. Use junto com a `react-frontend` ao começar uma tela nova ou o design system.
- `web-design-guidelines` (Vercel): revisão de UI/UX e acessibilidade dos arquivos do frontend; use no `executar-revisao` e antes de fechar tarefas de tela.
NÃO instale, atualize ou remova skills sem perguntar.
