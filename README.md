# EasyEscala

**Gestão de escala de trabalho que acompanha a lei.** Monte a escala do mês em minutos e saiba, antes de publicar, o que está fora da CLT e da nova jornada de trabalho.

![Java](https://img.shields.io/badge/Java-25-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-4-6DB33F?logo=springboot&logoColor=white)
![Spring Modulith](https://img.shields.io/badge/Spring_Modulith-2.2-6DB33F?logo=spring&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-18_+_RLS-4169E1?logo=postgresql&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?logo=react&logoColor=black)
![TypeScript](https://img.shields.io/badge/TypeScript-6-3178C6?logo=typescript&logoColor=white)
![Vite](https://img.shields.io/badge/Vite-8-646CFF?logo=vite&logoColor=white)
![Tailwind CSS](https://img.shields.io/badge/Tailwind_CSS-4-06B6D4?logo=tailwindcss&logoColor=white)
![Playwright](https://img.shields.io/badge/E2E-Playwright-2EAD33?logo=playwright&logoColor=white)
![Cobertura backend](https://img.shields.io/badge/cobertura_backend-96%25-brightgreen)
![Cobertura frontend](https://img.shields.io/badge/cobertura_frontend-97%25-brightgreen)
![Licença MIT](https://img.shields.io/badge/licen%C3%A7a-MIT-blue)

---

## Sumário

- [O problema](#o-problema)
- [A solução](#a-solução)
- [Por que foi feito assim](#por-que-foi-feito-assim)
- [Arquitetura](#arquitetura)
- [Como foi feito: Spec-Driven Development com agentes de IA](#como-foi-feito-spec-driven-development-com-agentes-de-ia)
- [Status e roadmap](#status-e-roadmap)
- [Como rodar](#como-rodar)
- [Qualidade](#qualidade)
- [Estrutura do repositório](#estrutura-do-repositório)
- [Licença](#licença)

---

## O problema

Muitas empresas que trabalham em turnos (postos, farmácias, clínicas, hospitais, portarias, mercados, indústrias) montam a escala em planilha ou papel. **A planilha não avisa quando a lei muda.** E a lei mudou:

- **EC 141/2026** acaba com a escala 6x1, garante **2 repousos semanais** e reduz a jornada sem reduzir salário: **44 h → 42 h** (16/12/2026) **→ 40 h** (16/12/2027).
- **Portaria MTE 2.041/2026** regulamenta a emenda: média semanal no mês, regras de domingo, 12x36.
- Continuam valendo as regras da **CLT**: 11 h de interjornada, intervalos, no máximo 6 dias seguidos, feriado trabalhado com folga compensatória.

Errar a escala vira passivo trabalhista, e quem monta a escala raramente tem tempo de acompanhar cada portaria.

## A solução

O EasyEscala é um SaaS multi-empresa em que:

1. o **admin** monta a escala mensal por setor, a partir de padrões de ciclo (6x2, 5x2, 12x36...);
2. o sistema **valida a escala contra a lei vigente em cada data** e explica cada problema em português claro: o que a lei pede, o que a escala tem, o risco e a fonte (ex.: "CLT art. 66");
3. o sistema **avisa, mas não impede**: só o fisicamente impossível bloqueia (turnos sobrepostos, trabalho durante férias). Publicar com alerta legal exige confirmação explícita, registrada na versão;
4. o **funcionário** vê a própria escala e envia atestado; a escala publicada é imutável e cada alteração gera nova versão, com motivo e aviso só a quem foi afetado.

**Fora do escopo, por decisão:** registro de ponto, banco de horas e valores em R$. O produto planeja horas; não as registra (ponto com valor legal cai na Portaria MTP 671/2021, outro produto).

## Por que foi feito assim

| Decisão | Motivo |
|---|---|
| **Regras trabalhistas são dados com vigência**, nunca constantes no código | A lei mudou duas vezes em 12 meses. Um mês pode atravessar a mudança: a regra é resolvida **por data**, via `LaborPolicyProvider` e `EffectiveRulesResolver`, e a convenção coletiva só pode restringir dentro do limite legal. |
| **Avisa sem impedir** (severidades `BLOCKING`, `LEGAL_WARNING`, `ADVISORY`) | Quem responde pela escala é a empresa. Bloquear tudo trava a operação; avisar com clareza e registrar a confirmação protege sem engessar. |
| **Monolito modular** (Spring Modulith) | Um produto novo, um time pequeno: a simplicidade de um deploy só, com fronteiras entre módulos verificadas em teste (`ModularityTest`). Um módulo pode virar serviço no dia em que precisar. |
| **Multi-tenant em schema compartilhado + Row-Level Security** | `company_id` em toda tabela e uma segunda barreira no próprio PostgreSQL: mesmo um bug na aplicação não vaza dados de outra empresa. O tenant vem sempre da sessão, nunca da URL; fora do escopo, a resposta é 404. |
| **Papéis em `Membership`, não no usuário** | Uma pessoa pode ser admin de uma empresa e funcionária de outra. |
| **Eventos de domínio com registro e reenvio** | E-mails de convite, redefinição de senha e avisos do teste saem por eventos persistidos; se o SMTP cair, um job reenvia o que falhou. |
| **LGPD desde o início** | Token de convite e de senha com 32 bytes aleatórios, só o hash SHA-256 no banco e uso único. Sem CPF completo, token ou senha nos logs. Atestado é dado de saúde: armazenamento criptografado e acesso restrito e auditado. |
| **Cobrança nunca tira a escala do cliente** | Acima do limite do plano, só se bloqueiam novos funcionários; a escala e a consulta continuam. Assinatura suspensa vira somente leitura. |

## Arquitetura

### Visão geral

```mermaid
flowchart LR
    U[Navegador / PWA<br/>React + TanStack Query] -- REST + sessão + CSRF --> API
    subgraph API[Backend Spring Boot 4 · Spring Modulith]
        direction TB
        identity --> shared
        company --> shared
        billing --> shared
        notification --> shared
        platform --> company
        platform --> billing
        workforce -.-> shared
        scheduling -.-> shared
        absence -.-> shared
    end
    API -- JDBC + RLS --> DB[(PostgreSQL 18<br/>Flyway)]
    API -- SMTP --> M[Mailpit em dev]
    API -.-> S3[(MinIO<br/>atestados)]
```

Linhas pontilhadas: módulos e integrações das próximas fases.

| Módulo | Responsabilidade |
|---|---|
| `identity` | Login, sessão, bloqueio por tentativas, convites, redefinição de senha, papéis e escopo de acesso |
| `company` | Empresas, unidades e setores |
| `billing` | Assinatura, período de teste de 30 dias, limite de funcionários ativos |
| `notification` | Notificações no app e por e-mail |
| `platform` | Painel do administrador da plataforma |
| `workforce` | Funcionários, turnos, padrões de escala *(próxima fase)* |
| `scheduling` | Escala mensal e motor de regras, em arquitetura hexagonal *(próxima fase)* |
| `absence` | Férias, afastamentos e atestados *(próxima fase)* |
| `shared` | Erros (RFC 9457), auditoria, rate limit, eventos, multi-tenancy |

### Isolamento entre empresas

```mermaid
sequenceDiagram
    participant B as Navegador
    participant F as Filtros (sessão, CSRF, rate limit)
    participant S as Serviço
    participant DS as TenantAwareDataSource
    participant PG as PostgreSQL (RLS)
    B->>F: requisição com cookie de sessão
    F->>F: resolve usuário, empresa ativa e papel
    F->>S: AccessScope (nunca da URL ou do corpo)
    S->>DS: pega conexão
    DS->>PG: set_config('app.company_id', ...)
    S->>PG: SELECT ... (com company_id)
    PG-->>S: só linhas da empresa (policy RLS)
```

### Ciclo de vida da escala *(próxima fase)*

```mermaid
stateDiagram-v2
    [*] --> DRAFT: gerar a partir do padrão
    DRAFT --> DRAFT: editar livremente<br/>(violações recalculadas)
    DRAFT --> PUBLISHED: publicar<br/>(confirmar alertas legais)
    PUBLISHED --> SUPERSEDED: alterar (versão N+1<br/>com motivo obrigatório)
    SUPERSEDED --> [*]
```

## Como foi feito: Spec-Driven Development com agentes de IA

O projeto é desenvolvido com agentes de IA (Claude Code, Codex) num fluxo de **Spec-Driven Development**: nenhuma linha de código nasce sem especificação aprovada, e cada etapa gera um artefato revisado por uma pessoa.

```mermaid
flowchart LR
    V[Visão do produto] --> P[PRD<br/>requisitos e critérios]
    P --> T[Techspec<br/>decisões técnicas]
    T --> K[Tasks<br/>uma por commit]
    K --> E[Execução<br/>código + testes]
    E --> Q[QA<br/>contra o PRD, com E2E]
    Q -->|bugs viram tarefas| K
    Q --> R[Revisão<br/>diff vs techspec e rules]
    R -->|ajustes viram tarefas| K
    R --> PR[Pull request]
```

**O que mantém a qualidade:**

- **[`AGENTS.md`](AGENTS.md)**: contexto e restrições para qualquer agente (lido por Codex, Cursor e outros; o [`CLAUDE.md`](CLAUDE.md) o importa). Exemplos: não aplicar migrations sozinho, não colocar limite legal como constante, não ler o tenant da URL.
- **[`.agents/rules/`](.agents/rules)**: padrões de código, Java, API, testes, estrutura de pastas e **regras de domínio** (a lei trabalhista como o sistema a entende).
- **[`.agents/skills/`](.agents/skills)**: uma skill por etapa do fluxo (`criar-prd`, `criar-techspec`, `criar-tasks`, `executar-task`, `executar-qa`, `executar-revisao`) e regras de React. As skills de terceiros estão fixadas por commit em [`skills-lock.json`](skills-lock.json).
- **Orçamento de uso**: antes de cada tarefa o agente confere os limites do plano e só começa o que consegue terminar com testes verdes e commit.

**Artefatos da primeira funcionalidade** ([`tasks/prd-fundacao/`](tasks/prd-fundacao)):

| Etapa | Documento | Resultado |
|---|---|---|
| Requisitos | [`prd.md`](tasks/prd-fundacao/prd.md) | Empresas, acesso e período de teste |
| Técnica | [`techspec.md`](tasks/prd-fundacao/techspec.md) | Modelo, API, segurança e testes |
| Tarefas | [`tasks.md`](tasks/prd-fundacao/tasks.md) | 24 tarefas, uma por commit |
| QA | [`qa.md`](tasks/prd-fundacao/qa.md) | Reprovado com 2 bugs → corrigidos → **aprovado** |
| Revisão | [`revisao.md`](tasks/prd-fundacao/revisao.md) | 1 crítico e 6 importantes → corrigidos → **pronto para PR** |

A visão completa do produto, com o contexto legal e as decisões, está em [`EasyEscala-visao.md`](EasyEscala-visao.md).

## Status e roadmap

- [x] **Fundação**: empresas, login, papéis, convites, redefinição de senha, período de teste, notificações, painel da plataforma
- [ ] **MVP**: unidades e setores, funcionários (com importação por planilha), turnos e padrões, escala mensal com motor de regras por vigência, convenção coletiva, atestados, exportação em PDF/Excel
- [ ] **Fase 2**: troca de turnos, empréstimo entre setores, sugestão automática de escala (Timefold)
- [ ] **Fase 3**: assistente com LLM local

## Como rodar

**Pré-requisitos:** Docker, Java 25 e Node.js com npm.

```bash
# 1. Infraestrutura (PostgreSQL e Mailpit)
cp .env.example .env
docker compose up -d

# 2. Backend (http://localhost:8080)
cd backend && ./mvnw spring-boot:run

# 3. Frontend (http://localhost:5173)
cd frontend && npm install && npm run dev
```

O primeiro administrador da plataforma é criado a partir de `EASYESCALA_BOOTSTRAP_ADMIN_*` no `.env`. Os e-mails de dev aparecem no Mailpit, em http://localhost:8025.

| Comando | O que faz |
|---|---|
| `cd backend && ./mvnw verify` | Testes de unidade e integração (Testcontainers), cobertura e verificação dos módulos |
| `cd frontend && npm test` | Testes do frontend (Vitest + Testing Library + MSW) |
| `cd frontend && npm run lint && npm run typecheck` | Lint e tipos |
| `cd frontend && npm run generate:api` | Gera os tipos da API a partir do OpenAPI do backend |
| `cd e2e && npx playwright test` | Testes E2E (com infraestrutura, backend e frontend no ar) |

## Qualidade

| Verificação | Resultado na fundação |
|---|---|
| Backend: `./mvnw verify` | 188 testes, 96,8% de linhas |
| Frontend: Vitest | 245 testes, 97,1% de linhas; lint e typecheck sem erros |
| E2E: Playwright | Onboarding completo e redefinição de senha |
| Fronteiras de módulo | `ModularityTest` (Spring Modulith) |

Regras de código: classes de até 100 linhas, métodos de até 30, componentes React de até 30, erros no formato RFC 9457 e acessibilidade (HTML semântico, foco e teclado).

## Estrutura do repositório

```text
.
├── backend/          API REST (Java 25, Spring Boot 4, Spring Modulith, Flyway)
├── frontend/         Web/PWA (React 19, Vite, Tailwind, TanStack Query)
├── e2e/              Testes ponta a ponta (Playwright)
├── infra/            Configuração da infraestrutura local
├── tasks/            Artefatos do SDD por funcionalidade (prd, techspec, tasks, qa, revisão)
├── .agents/          Rules e skills para agentes de IA
├── AGENTS.md         Contexto e restrições para agentes
└── EasyEscala-visao.md  Visão do produto
```

## Licença

Distribuído sob a licença [MIT](LICENSE). As skills de terceiros em `.agents/skills/` mantêm as licenças dos seus autores.

> **Aviso:** o EasyEscala aponta riscos da escala com base na legislação, mas não substitui orientação jurídica.
