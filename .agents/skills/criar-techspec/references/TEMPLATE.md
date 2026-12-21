# Techspec: [Nome da funcionalidade]

| Campo | Valor |
|---|---|
| PRD | `tasks/prd-[slug]/prd.md` |
| Status | Rascunho / Em revisão / Aprovada |
| Data | AAAA-MM-DD |

## 1. Resumo técnico

[3 a 5 frases: a abordagem escolhida e as partes do sistema envolvidas.]

## 2. Análise do código atual

- **Módulos afetados:** [pastas e classes/componentes]
- **Código parecido para seguir como referência:** [caminhos]
- **Padrões do projeto que se aplicam:** [rules, convenções]

## 3. Arquitetura

[Como as peças conversam. Um diagrama mermaid quando ajudar.]

## 4. Modelo de dados

[Entidades, campos, tipos, restrições, índices. Migration necessária?]

## 5. Contratos de API

| Método | Rota | Entrada | Saída (sucesso) | Erros |
|---|---|---|---|---|
| POST | `/api/...` | `{ ... }` | `201 { ... }` | `400`, `404`, `409` |

## 6. Frontend

- **Telas/componentes novos:** [nomes e responsabilidades]
- **Componentes alterados:** [nomes]
- **Estados:** carregando, vazio, erro, sucesso
- **Hooks e services:** [nomes]

## 7. Decisões técnicas

| Decisão | Por quê | Alternativa descartada |
|---|---|---|
| [ex.: validar cupom no backend] | [regra de negócio não pode ficar no cliente] | [validar no frontend] |

## 8. Segurança e privacidade

[Autenticação, autorização, validação de entrada, dados pessoais (LGPD), limites de uso.]

## 9. Estratégia de testes

| Nível | O que cobrir | Ferramenta |
|---|---|---|
| Unitário | [regras de negócio] | [JUnit / Vitest] |
| Integração | [endpoint + banco] | [Spring Boot Test + Testcontainers] |
| E2E | [fluxo principal do PRD] | [Playwright] |

## 10. Dependências

[Bibliotecas ou serviços novos, com versão e motivo. "Nenhuma" é uma resposta válida.]

## 11. Riscos técnicos

| Risco | Impacto | Mitigação |
|---|---|---|

## 12. Rastreabilidade

| Requisito do PRD | Onde é atendido |
|---|---|
| RF-01 | [endpoint, componente, teste] |

## 13. Fora do escopo técnico

[O que não será feito agora, mesmo sendo tentador.]
