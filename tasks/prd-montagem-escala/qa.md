# QA: Montagem da escala

Data: 2026-12-24 · Resultado: REPROVADO (todos os critérios de aceitação passaram, mas 2 comportamentos pedidos no PRD não existem)

Ambiente: branch `feat/montagem-escala` (commit 8bed3a8), docker-compose + backend + frontend locais, migrations V1–V16 já aplicadas. Além da suíte E2E do projeto, foram usados roteiros avulsos de QA com Playwright (fora do repositório): 6 de critérios contra a API real, 1 de desempenho e 3 no navegador. As capturas estão em `qa-evidencias/`; empresas, pessoas e CPFs são fictícios.

## Verificações automáticas

| Comando | Resultado |
|---|---|
| `cd backend && ./mvnw verify` | exit 0: 318 testes de unidade e 374 de integração, nenhuma falha |
| `cd frontend && npm run lint` | sem avisos |
| `cd frontend && npm run typecheck` | sem erros |
| `cd frontend && npx vitest run --coverage` | 85 arquivos, 438 testes; linhas 96,3%, branches 87,9% |
| `cd frontend && npm run build` | build ok |
| `cd e2e && npx playwright test` | 5 de 5 verdes, rodando sozinho (ver nota) |
| Roteiros de QA | 10 cenários verdes na versão final |

Nota: na 1ª execução, o `cadastros.spec.ts` falhou porque rodou junto com os roteiros de QA e o limite de logins por minuto respondeu "Muitas tentativas". Sozinho, passou. Os roteiros de QA também falharam em rodadas iniciais por erros deles (rota, texto esperado, `If-Match`, limite de logins e um turno de teste com 11 h em vez de 12 h); foram corrigidos e repetidos.

## Critérios de aceitação

| Requisito | Critério | Resultado | Evidência |
|---|---|---|---|
| RF-01 | Semana começa no sábado: totais de sábado a sexta | passou | API: semanas em 30/01, 06/02, 13/02...; `rf01-geral.png` |
| RF-02 | Turno M no domingo: 06:00–13:00, 6 h | passou | API: 06:00–13:00; semana com 4 T + M de domingo = 34 h |
| RF-03 | 22:00–06:00 no dia 10 fica no dia 10; descanso conta das 06:00 do dia 11 | passou | API: aviso com 7 h (11/02 06:00 → 13:00) |
| RF-02 / RF-03 | Fim igual ao início vale como 24 h | passou | API: turno 07:00–07:00 criado e escalado (23 h + 1 h de intervalo) |
| RF-04 / RF-05 | 12x36 com 2 posições; 6x1 não aparece | passou | API e tela: 5x2, 12x36, 4x2, 4x3, 24x48, 24x72, 12x60, 12x72; `rf05-modelos.png` |
| RF-06 | Ajuste de posição só para João | passou | API: só 07/01 e 21/01 mudam, só para João; tela: "Dia 3" como folga só para Bia |
| RF-07 | Prévia avisa mais de 6 dias seguidos | passou | Tela: "Muitos dias seguidos de trabalho"; caso de 9 dias em `shouldWarnWhenOverridesMakeNineDaysInARow`; `rf07-previa.png` |
| RF-06 | Nova atribuição em 01/03 encerra a anterior em 28/02, com histórico | passou | API: 01/01–28/02 e 01/03 em diante |
| RF-08 | Feriado municipal da Principal não vale na Filial | passou | API: 10/02 é feriado na Principal e dia útil na Filial |
| RF-08 | Empresa nova já tem 25/12 e 01/01 | passou | API e `rf08-feriados.png` |
| RF-09 / RF-28 | Domingo com 1 de 2 no M: atenção "falta 1" | passou com ressalva | API: atenção com `missing: 1`; a tela escreve "1 de 2 pessoas" (observação 1); `rf13-rf28-grade-cobertura.png` |
| RF-10 | Admitido no dia 15: dias 1 a 14 travados e vazios | passou | API: `BEFORE_ADMISSION` nos 14 dias |
| RF-14 | Mudar o padrão de Ana não altera o rascunho | passou | API: dias idênticos após nova atribuição; `shouldKeepDraftWhenPatternChanges` |
| RF-11 | Regerar só Ana; Bruno mantém edições | passou | API e tela (com o aviso de perda das mudanças); `rf11-regerar.png` |
| RF-12 | 3 células pelo teclado viram folga | passou | Tela: Shift+setas, Enter, Folga; `rf12-tres-folgas.png` |
| RF-13 | 5 turnos de 7 h = 35 h | passou | API: 2.100 min |
| RF-13 | 22:00–05:00 = 8 h noturnas | passou | API: 480 min |
| RF-15 / RF-17 / RF-20 | Sáb T + dom M: aviso de 9 h, com lei, risco e texto de orientação; salva | passou | Tela: "Lei: 11 h de descanso entre jornadas (CLT art. 66)", "João Pista: 9 h (sáb 21:00 → dom 06:00)", risco e "Não são um parecer jurídico"; `rf15-painel.png` |
| RF-16 | Turno em dia de férias recusado com motivo | passou | Tela: "Nada foi salvo..." e "Férias em 10/02"; `rf16-recusa.png` |
| RF-16 | Desligado no dia 20: turno no dia 22 recusado | passou | API: 422, célula `DISMISSED`; dia 20 aceito. Turno sobreposto e turno antes da admissão também recusados |
| RF-18 / RF-24 | Dezembro/2026: 44 h até 15/12, 42 h a partir de 16/12 | passou | API: limite 2.640 min na semana de 07/12 e 2.520 na de 21/12; na semana de 14/12, que cruza a mudança, proporcional (2.554) |
| RF-24 | 12x36 com 16 plantões de 12 h em mês de 31 dias mostra o excedente | passou | API: 192 h contra 186 h, 6 h a mais |
| RF-24A | Jornada diária acima do máximo avisa; 12x36 de 12 h não | passou | API: 23 h avisa com 13 h de excedente; 12x36 sem aviso |
| RF-19 | 31/01 até 21:00 e 01/02 às 05:00: aviso em fevereiro | passou | API: 8 h de descanso |
| RF-22 | 7 dias seguidos avisa, 6 não | passou | API |
| RF-23 | Semana com 1 folga avisa | passou | API: 1 de 2 repousos |
| RF-25 | 8 h com intervalo de 30 min avisa | passou | API: "CLT art. 71" |
| RF-26 | Comércio: grave com 3 domingos; demais: atenção só com 4 | passou | API: os dois casos, trocando a configuração na mesma escala |
| RF-27 / RF-31 | Feriado trabalhado sem folga: aviso e saldo 1; folga de feriado na sexta: some e volta a 0 | passou | API |
| RF-27 | Feriado na folga não muda o saldo; 12x36 não gera folga | passou | API: saldo 0 nos dois casos |
| RF-29 | 3 pessoas no M: uma em cada faixa de café | passou | API: 08:00, 09:00 e 10:00 |
| RF-30 | Mínimo 2, as duas no café às 09:00: atenção | passou | API: 0 de 2 às 09:00 |
| RF-32 | Saldo inicial de 2 para Carla | passou | API e `rf31-rf32-funcionario.png` ("2 folgas devidas") |
| RF-33 | Ana (1 feriado) antes de Bruno (3); aplicar com um clique | passou | API e tela; `rf33-fila.png` |
| RF-34 | Conhecido no mês seguinte: recolhido e sem confirmação | passou | API: março publicado sem confirmar; E2E: "Avisos conhecidos" |
| RF-34 | Desfeito: volta a pedir confirmação | passou | API: 409 |
| RF-34 | Motivo vazio recusado | passou | API: 400; tela: "Escreva o motivo com pelo menos 10 letras."; `rf34-motivo-vazio.png` |
| RF-35 | 2 avisos graves: mostra e exige confirmação; versão guarda autor, data e avisos | passou | API: 409 com os 2; banco: autor, data e 2 avisos gravados; `rf35-confirmar.png` |
| RF-35 | Publicada é somente leitura | passou | API: 409 "já foi publicada"; tela sem edição, com data e autor; `rf35-publicada.png` |
| RF-36 | Gestor do setor A contra o setor B: "não encontrado" | passou | API: 404 em 12 operações; `rf36-gestor-outro-setor.png` |
| RF-37 | Configurações não editáveis para o gestor | passou | Menu só com Funcionários e Escala; a rota direta volta para Funcionários; API: 404 nas 5 escritas |
| RF-38 | Empresa suspensa: gerar, editar e publicar recusados; escala visível | passou | API: 403 "Assinatura suspensa. Fale com o suporte."; leitura 200; `rf38-suspensa.png`, `rf38-recusa.png` |

### Requisitos não funcionais e caminhos alternativos

| Item | Resultado | Evidência |
|---|---|---|
| Revalidação em menos de 1 s (50 pessoas, 31 dias) | passou | 10 edições: 177 a 203 ms na API; 494 ms do clique até a célula mudar na tela |
| Concorrência sem sobrescrever | passou | API: 412; tela: aviso e "Recarregar escala"; `concorrencia.png` |
| Auditoria com autor e data | passou | `audit_events`: publicação, aviso conhecido criado e desfeito, todos com autor. Saldo inicial e atribuição: conferidos só no código |
| Funcionário sem padrão: dias vazios | passou | API: `UNSET`; tela: "Sem padrão" |
| Primeiro mês: usa só o mês atual **e avisa isso** | **falhou** | Bug 1 |
| Painel: cada item leva à célula (§9) | **falhou** | Bug 2 |

Não testável nesta etapa: a meta de "menos de 30 minutos" para montar o mês (depende do piloto) e o padrão real do Posto Itobi (faltam os dados do posto, PRD §13).

## Bugs encontrados

| # | Descrição | Passos para reproduzir | Severidade |
|---|---|---|---|
| 1 | No primeiro mês, a tela não avisa que os dias anteriores são desconhecidos. As regras que olham para trás podem não apontar um problema real da virada do mês, e a tela pode dizer "Nenhum problema encontrado." | Gerar fevereiro/2027 num setor sem escala de janeiro. Não há texto sobre isso na tela, nem no código do frontend ou da API | Média |
| 2 | Os itens do painel "Problemas da escala" são só texto: não levam à célula, como pede o PRD §9 | Gerar uma escala com um aviso e clicar no item, ou tentar alcançá-lo com Tab | Média |
| 3 | No diálogo "Novo padrão", o campo "Turno do modelo" passa da borda da caixa quando há turno de nome comprido | Cadastrar o turno "NN · Noite sem intervalo" e abrir Configurar escala > Padrões > Novo padrão (1280 px); `rf05-modelos.png` | Baixa |

## Observações de UX e acessibilidade

1. A falta de cobertura aparece como "Manhã, 06/02: 0 de 1 pessoas"; o PRD exemplifica "falta 1 no turno M". A informação é equivalente, mas "de 1 pessoas" está errado no singular.
2. Um setor sem funcionários oferece "Gerar rascunho"; só depois de gerar aparece "Ninguém está neste setor neste mês". `estado-setor-vazio.png`
3. Se o gestor abre o link de um setor que não é dele, a mensagem está certa, mas o campo "Setor" mostra o setor dele, como se o erro fosse nele.
4. Com muitos turnos, as cores se repetem quase iguais (D e T). O código na célula evita a ambiguidade.
5. Na empresa suspensa, "Publicar" e "Regerar funcionários" continuam habilitados. A faixa no topo explica, e a recusa é clara.
6. Teclado: setas, Shift+setas e Enter funcionam; o foco volta à célula ou ao botão depois do diálogo. Cada célula tem nome com data, turno, café e problemas, e a linha dá o funcionário. O resumo dos problemas usa `aria-live="polite"`.
7. Celular (390 px): a página não rola na horizontal, a coluna de nomes fica fixa e "Selecionar vários" marcou 3 dias. `celular-selecionar-varios.png`
8. Não medidos: contraste WCAG AA com ferramenta e uso com leitor de tela real.
