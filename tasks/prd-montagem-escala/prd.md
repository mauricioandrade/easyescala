# PRD: Montagem da escala

| Campo | Valor |
|---|---|
| Slug | `montagem-escala` |
| Status | Aprovado |
| Data | 2026-12-22 |
| Responsável | Mauricio |

## 1. Visão geral

Esta entrega cobre o coração do EasyEscala (visão §6.1). O admin e o gestor geram o rascunho da escala mensal de um setor a partir do padrão de cada funcionário e ajustam numa grade. O sistema avisa, a cada mudança, o que a lei pede e o que a escala tem. Depois, eles publicam a escala. A entrega traz também a configuração mínima para isso existir:
- turnos e padrões de escala;
- atribuição do padrão ao funcionário, com as folgas fixas dele;
- feriados e cobertura mínima;
- os itens do piloto: café escalonado, saldo e fila de feriados, avisos conhecidos.

É o que falta para o Posto Itobi montar a primeira escala do mês no sistema. Alterar a escala publicada (com motivo e notificação), a visão do funcionário e a exportação ficam para o próximo PRD.

## 2. Problema

- **Sem escala:** depois dos cadastros, a empresa tem setores e funcionários, mas ainda não consegue montar escala no sistema.
- **Folgas fixas e feriados:** no posto, a escala é combinada de boca (visão §11.4). A dor principal é definir as folgas fixas do mês e a rotação de feriados. Folgas mal posicionadas na virada de semana geram mais de 6 dias seguidos de trabalho sem ninguém perceber.
- **Lei nova:** a EC 141/2026 e a Portaria 2.041/2026 mudaram a lei: 42 h desde 16/12/2026, 40 h em 16/12/2027, 2 repousos por semana e fim da 6x1. As empresas ainda montam escala sem saber quais regras estão quebrando nem qual o risco.
- **Pista descoberta:** sem cobertura mínima e café escalonado, a pista pode ficar vazia num turno ou num horário de café.

## 3. Metas e métricas de sucesso

| Meta | Métrica | Valor atual | Alvo |
|---|---|---|---|
| Escala do mês rápida | Tempo para o admin do Posto Itobi montar e publicar a escala de um mês, com folgas fixas e feriados resolvidos, depois de configurar turnos e padrões (combinado com o piloto, visão §11.3) | Não existe (escala combinada de boca) | Menos de 30 minutos |
| Nenhuma regra quebrada sem aviso | Regras do núcleo da lei (RF-21 a RF-28) cobertas por testes tabelados, inclusive nas datas de transição da lei e em meses de 28, 30 e 31 dias | 0 | 100% (critério de pronto) |
| Nenhum vazamento entre setores | Funcionalidades com dados de setor cobertas por teste "gestor do setor A contra o setor B" que passa | — | 100% (critério de pronto) |

## 4. Usuários

| Persona | Descrição | O que precisa |
|---|---|---|
| Admin da empresa (`COMPANY_ADMIN`) | Dono ou gerente | Configurar turnos, padrões, feriados, coberturas e configurações da escala; montar e publicar a escala de qualquer setor |
| Gestor (`MANAGER`) | Quem cuida de um ou mais setores | Atribuir padrões, montar e publicar a escala dos seus setores, sem ver os outros |
| Funcionário (`EMPLOYEE`) | Quem trabalha na escala | Nesta entrega, nada muda para ele: a visão da escala vem no próximo PRD |

## 5. Histórias de usuário

- **US-01**: Como admin, quero cadastrar os turnos da empresa, com horário diferente em domingo e feriado, intervalo e faixas de café, para montar a escala com os horários reais.
- **US-02**: Como admin, quero cadastrar padrões de escala como ciclos de turnos e folgas, partindo de modelos prontos, para não montar dia a dia.
- **US-03**: Como admin ou gestor, quero atribuir um padrão a cada funcionário, com a data de início do ciclo e as folgas fixas dele, para que o rascunho já saia certo.
- **US-04**: Como admin, quero manter os feriados (nacionais já carregados e locais por unidade), para que a escala os considere.
- **US-05**: Como admin, quero definir a cobertura mínima por turno e tipo de dia em cada setor, para saber quando a pista fica descoberta.
- **US-06**: Como admin ou gestor, quero gerar o rascunho do mês de um setor e ajustá-lo numa grade, para montar a escala em minutos.
- **US-07**: Como admin ou gestor, quero ver, a cada mudança, os problemas da escala, com o que a lei pede, o que a escala tem e o risco, para decidir com informação.
- **US-08**: Como admin ou gestor, quero marcar um aviso recorrente como conhecido, com o motivo, para não confirmar o mesmo acordo todo mês.
- **US-09**: Como admin ou gestor, quero que o café seja distribuído entre as faixas do turno e que o sistema avise quando a pista ficaria abaixo do mínimo.
- **US-10**: Como admin ou gestor, quero ver o saldo de folgas de feriado de cada funcionário e a sugestão de quem trabalha no próximo feriado, para fazer a rotação com justiça.
- **US-11**: Como admin ou gestor, quero publicar a escala, confirmando os avisos graves, para que ela vire a versão oficial do mês.

## 6. Fluxos principais

### Fluxo 1: configurar a escala da empresa (admin, uma vez)
1. Em configurações da escala, o admin define o dia de início da semana (padrão: segunda-feira) e se a empresa é de comércio (regra do domingo).
2. Cadastra os turnos. Exemplo:
   - "M": 05:00–13:00 nos dias úteis e 06:00–13:00 em domingo e feriado, intervalo de 1 h, café às 08:00, 09:00 ou 10:00;
   - "T": 13:00–21:00, café às 14:00, 15:00 ou 16:00.
3. Cadastra um padrão, a partir de um modelo pronto (5x2, 12x36, 4x2...) ou do zero. Exemplo: o rodízio de 14 dias do posto, ancorado num sábado.
4. Confere os feriados nacionais, já carregados, e cadastra os municipais e estaduais da unidade.
5. Define a cobertura mínima de cada setor por turno e tipo de dia. Exemplo: pista com 2 no turno M e 2 no turno T, todos os dias.

### Fluxo 2: atribuir padrão e folgas fixas
1. No funcionário, o admin ou o gestor escolhe o padrão, a data de âncora (o dia que corresponde à 1ª posição do ciclo) e a data a partir da qual a atribuição vale.
2. Troca posições do ciclo só para esse funcionário. Exemplo: folga na quarta da semana 1 e na sexta da semana 2.
3. O sistema mostra uma prévia das próximas semanas com os avisos que o padrão sozinho já gera (ex.: 9 dias seguidos).

### Fluxo 3: montar a escala do mês
1. O admin ou o gestor escolhe o setor (entre os que pode ver) e o mês.
2. Gera o rascunho. Cada funcionário ativo no mês recebe os dias pelo seu padrão e ajustes:
   - em domingo e feriado, o turno usa o horário de domingo/feriado;
   - os dias fora do vínculo (antes da admissão, depois do desligamento) ficam travados;
   - o café é distribuído entre as faixas do turno.
3. A grade mostra:
   - funcionários nas linhas e dias nas colunas, com os feriados destacados;
   - uma linha de cobertura por turno;
   - os totais de cada funcionário: horas da semana, do mês e noturnas;
   - o painel de problemas.
4. O admin seleciona uma ou mais células (mouse ou teclado) e escolhe turno, folga, folga de feriado ou ausência (férias, atestado, outro afastamento). Também pode trocar o horário do café. A cada mudança o sistema revalida.
5. Para cada feriado do mês, o sistema mostra a fila de quem deveria trabalhar. O admin aplica com um clique ou ajusta.
6. Marca como conhecido um aviso recorrente que é acordo da empresa, informando o motivo.
7. Publica. Se houver avisos graves não conhecidos, eles aparecem numa lista com o botão "Publicar mesmo assim". A versão publicada fica gravada com quem publicou, quando e quais avisos estavam ativos.

**Caminhos alternativos e erros:**
- **Problema impossível:** a mudança não é salva e o motivo aparece. Exemplos: turno num dia de férias, turno fora do vínculo, dois turnos sobrepostos.
- **Funcionário sem padrão:** aparece na grade com os dias vazios e é preenchido à mão.
- **Regerar um funcionário:** o rascunho já existe e um padrão mudou. O admin escolhe os funcionários a regerar e confirma que as edições manuais deles se perdem; os demais não mudam.
- **Setor fora do escopo:** o gestor recebe "não encontrado".
- **Empresa `SUSPENDED`:** vê a escala, mas não altera nem publica.
- **Escala publicada:** fica somente leitura (alterar com motivo vem no próximo PRD).
- **Primeiro mês:** quando não há escala do mês anterior no sistema, as regras que olham os 6 dias anteriores usam só o mês atual e avisam isso.

## 7. Requisitos funcionais

| ID | Requisito | Entradas | Saídas / ações | História | Prioridade |
|---|---|---|---|---|---|
| RF-01 | O admin deve configurar, para a empresa, o dia de início da semana da escala e se a empresa é de comércio | Dia da semana, comércio sim/não | Configuração salva; totais semanais e regras usam a semana configurada | US-01 | Must |
| RF-02 | O admin deve cadastrar, editar e arquivar turnos com código curto, nome, horário de início e fim, horário diferente em domingo e feriado (opcional), duração do intervalo e faixas de horário do café | Dados do turno | Turno disponível para padrões e para a grade | US-01 | Must |
| RF-03 | Um turno pode atravessar a meia-noite e pertence ao dia em que começa | Turno 22:00–06:00 | Horas e regras contam do início ao fim reais | US-01 | Must |
| RF-04 | O admin deve cadastrar, editar e arquivar padrões de escala como ciclos de N posições, cada posição sendo um turno ou folga | Nome, posições | Padrão disponível para atribuir | US-02 | Must |
| RF-05 | O admin deve poder criar um padrão a partir de modelos prontos (5x2, 12x36, 4x2, 4x3, 24x48, 24x72, 12x60, 12x72); a 6x1 não é oferecida | Modelo, turnos | Padrão pré-preenchido para ajustar | US-02 | Should |
| RF-06 | O admin e o gestor (nos seus setores) devem atribuir um padrão ao funcionário, com data de âncora, data de início de vigência e ajustes de posições só para ele (folgas fixas) | Funcionário, padrão, datas, ajustes | Atribuição com histórico; a anterior termina na véspera da nova | US-03 | Must |
| RF-07 | Ao atribuir, o sistema deve mostrar a prévia das próximas semanas com os avisos que o padrão gera | Atribuição | Prévia com avisos | US-03 | Should |
| RF-08 | Os feriados nacionais devem vir carregados; o admin deve cadastrar e remover feriados estaduais e municipais por unidade | Data, nome, unidade | Feriado considerado nas escalas da unidade | US-04 | Must |
| RF-09 | O admin deve definir a cobertura mínima de cada setor por turno, com valor para dia útil, sábado, domingo e feriado; o gestor vê a dos seus setores | Setor, turno, quantidades | Cobertura usada na grade e nos avisos | US-05 | Must |
| RF-10 | O admin e o gestor (nos seus setores) devem gerar o rascunho do mês de um setor a partir das atribuições, considerando as datas de vigência, o vínculo de cada funcionário, os feriados e o horário de domingo/feriado | Setor, mês | Rascunho com um dia por funcionário ativo no mês | US-06 | Must |
| RF-11 | Regerar o rascunho deve ser feito por funcionário escolhido, com confirmação de que as edições manuais dele se perdem | Funcionários | Só os escolhidos são substituídos | US-06 | Must |
| RF-12 | A grade deve permitir selecionar uma ou mais células por mouse ou teclado e aplicar turno, folga, folga de feriado, férias, atestado ou outro afastamento | Células, valor | Dias alterados e revalidados | US-06 | Must |
| RF-13 | A grade deve mostrar, por funcionário, as horas planejadas por semana e no mês, e as horas noturnas (hora reduzida), e por turno e dia a quantidade escalada contra a cobertura mínima | Rascunho | Totais e linha de cobertura | US-06 | Must |
| RF-14 | Depois de gerado, o rascunho é a fonte da verdade: mudar um padrão ou uma atribuição não altera dias já gerados | Mudança de padrão | Rascunho igual até regerar | US-06 | Must |
| RF-15 | A cada mudança o sistema deve recalcular e mostrar os problemas da escala com severidade (impossível, aviso grave, atenção), funcionário, datas e mensagem com o que a lei pede, o que a escala tem, o risco e a fonte | Rascunho | Painel e marcação nas células | US-07 | Must |
| RF-16 | Problemas impossíveis devem impedir salvar: dois turnos sobrepostos da mesma pessoa, turno em dia de férias, atestado ou afastamento, turno antes da admissão ou depois do desligamento, turno com fim antes do início | Mudança | Recusa com o motivo | US-07 | Must |
| RF-17 | Avisos graves e de atenção nunca impedem salvar nem publicar | Rascunho com avisos | Salva normalmente | US-07 | Must |
| RF-18 | As regras devem usar a lei vigente em cada data, inclusive num mês que cruza uma mudança de lei | Datas do mês | Limite de cada dia pela lei do dia | US-07 | Must |
| RF-19 | As regras que olham para trás (interjornada, dias seguidos, repouso, domingo) devem considerar os últimos dias do mês anterior quando houver escala dele no sistema | Escala do mês anterior | Aviso que cruza a virada do mês | US-07 | Must |
| RF-20 | O texto de cada aviso deve deixar claro que é uma orientação, não parecer jurídico | — | Texto padrão no painel | US-07 | Must |
| RF-21 | Aviso grave quando o descanso entre jornadas for menor que 11 h | Dias consecutivos | Aviso com as horas de descanso | US-07 | Must |
| RF-22 | Aviso grave quando houver mais de 6 dias seguidos de trabalho | Sequência de dias | Aviso com o período | US-07 | Must |
| RF-23 | Aviso grave quando uma semana da escala tiver menos de 2 repousos | Semana | Aviso com a semana | US-07 | Must |
| RF-24 | Aviso grave quando as horas planejadas passarem do limite semanal da lei ou da média do mês (com o excedente mostrado, como na 12x36) | Horas planejadas | Aviso com horas e excedente | US-07 | Must |
| RF-24A | Aviso grave quando a jornada planejada de um dia passar do máximo da lei com hora extra (8 h + 2 h; na 12x36, 12 h), decisão de 23/12/2026 | Dia de trabalho | Aviso com as horas e o excedente | US-07 | Must |
| RF-25 | Aviso grave quando o intervalo de um turno estiver fora da regra (acima de 6 h: de 1 h a 2 h; de 4 h a 6 h: 15 min) | Turno | Aviso com o intervalo | US-07 | Must |
| RF-26 | Regra do domingo: empresa de comércio, aviso grave após 3 semanas sem domingo de folga; demais empresas, atenção após 4 semanas | Domingos | Aviso conforme a configuração | US-07 | Must |
| RF-27 | Cada feriado trabalhado gera 1 folga devida no saldo do funcionário; aviso grave quando a folga não estiver marcada na mesma semana da escala do feriado; feriado na folga não gera nada; na 12x36 o feriado já é compensado (padrão da CLT) | Feriados trabalhados | Saldo atualizado e aviso | US-10 | Must |
| RF-28 | Atenção quando um turno num dia ficar abaixo da cobertura mínima | Cobertura | Aviso com turno, dia e faltantes | US-05 | Must |
| RF-29 | Ao gerar, o café de cada turno trabalhado deve ser distribuído entre as faixas do turno para equilibrar quantos estão em intervalo ao mesmo tempo; o admin pode trocar o horário | Turnos, faixas | Horário de café em cada dia trabalhado | US-09 | Must |
| RF-30 | Atenção quando, num horário de café, o número de pessoas trabalhando no turno ficar abaixo da cobertura mínima | Cafés, cobertura | Aviso com horário e dia | US-09 | Must |
| RF-31 | O admin e o gestor (nos seus setores) devem ver o saldo de folgas de feriado de cada funcionário; marcar "folga de feriado" num dia baixa o saldo | Funcionário | Saldo com histórico | US-10 | Must |
| RF-32 | O admin deve poder informar um saldo inicial de folgas de feriado devidas e quantos feriados cada funcionário trabalhou no ano, com observação | Funcionário, valores | Saldo e fila partem desses valores | US-10 | Should |
| RF-33 | Para cada feriado do mês, o sistema deve sugerir a ordem de quem trabalha (quem trabalhou menos feriados no ano e quem não trabalhou o último vem primeiro); o admin aplica com um clique ou ajusta | Feriado, cobertura | Sugestão aplicada na grade | US-10 | Should |
| RF-34 | O admin (qualquer setor) e o gestor (seus setores) devem marcar um aviso recorrente como conhecido, por regra e funcionários, com motivo obrigatório; pode ser desfeito | Regra, funcionários, motivo | Aviso recolhido, visível e sem confirmação ao publicar; registro de quem, quando e motivo | US-08 | Must |
| RF-35 | O admin e o gestor (seus setores) devem publicar a escala; avisos graves não conhecidos exigem confirmação explícita | Rascunho | Versão publicada com autor, data e avisos ativos; escala somente leitura | US-11 | Must |
| RF-36 | O gestor só vê, gera, edita e publica escalas e atribuições dos seus setores; fora disso recebe "não encontrado" | Acesso do gestor | Recusa como inexistente | US-06 | Must |
| RF-37 | Turnos, padrões, feriados, coberturas e configurações da escala são só do admin; o gestor só consulta | Acesso do gestor | Itens de configuração fora do menu dele | US-01 | Must |
| RF-38 | Empresa `SUSPENDED` continua somente leitura nesta entrega | Requisição de alteração | Recusa com "assinatura suspensa, fale com o suporte" | US-06 | Must |

### Critérios de aceitação

- **RF-01**
  - Dado início da semana no sábado, quando a grade mostra os totais semanais, então cada semana vai de sábado a sexta.
- **RF-02 / RF-03**
  - Dado o turno M (05:00–13:00; domingo e feriado 06:00–13:00), quando o dia é domingo, então a grade usa 06:00–13:00 e conta 6 h trabalhadas (7 h menos 1 h de intervalo).
  - Dado um turno 22:00–06:00 no dia 10, então ele aparece no dia 10, e o descanso até o próximo turno conta a partir das 06:00 do dia 11.
  - Dado um turno com fim igual ao início, quando o admin salva, então ele vale como turno de 24 h (decisão de 23/12/2026, para 24x48 e 24x72).
- **RF-04 / RF-05**
  - Dado o modelo 12x36, quando o admin cria o padrão, então o ciclo tem 2 posições (turno de 12 h, folga).
  - Dada a lista de modelos, então a 6x1 não aparece.
- **RF-06 / RF-07**
  - Dado o padrão de 14 dias ancorado no sábado 2027-01-02, quando o admin troca a posição 5 para folga só para João, então outros funcionários com o mesmo padrão não mudam.
  - Dados ajustes que formam 9 dias seguidos, quando o admin vê a prévia, então aparece o aviso de mais de 6 dias seguidos.
  - Dada uma atribuição vigente desde janeiro, quando é criada outra a partir de 1º de março, então a de janeiro termina em 28 de fevereiro e as duas ficam no histórico.
- **RF-08**
  - Dado o feriado municipal de Recife cadastrado na unidade Principal, quando o rascunho de um setor da unidade Filial (outro município) é gerado, então o dia não é feriado na Filial.
  - Dada uma empresa nova, então 25/12 e 01/01 já aparecem como feriados nacionais.
- **RF-09 / RF-28**
  - Dada a cobertura da pista com 2 no turno M aos domingos, quando um domingo tem 1 pessoa no M, então aparece atenção "falta 1 no turno M".
- **RF-10 / RF-14**
  - Dado um funcionário admitido no dia 15, quando o mês é gerado, então os dias 1 a 14 ficam travados e vazios.
  - Dado um rascunho gerado, quando o admin muda o padrão de Ana, então os dias de Ana no rascunho não mudam.
- **RF-11**
  - Dado um rascunho com edições em Ana e Bruno, quando o admin regera só Ana e confirma, então Ana volta ao padrão e Bruno mantém as edições.
- **RF-12**
  - Dadas 3 células selecionadas pelo teclado, quando o admin escolhe "folga", então os 3 dias viram folga.
- **RF-13**
  - Dado João com 5 turnos de 7 h na semana, então a coluna da semana mostra 35 h.
  - Dado um turno 22:00–05:00, então as horas noturnas mostram 8 h (7 h de relógio em hora reduzida de 52min30s).
- **RF-15 / RF-17 / RF-20**
  - Dado sábado T (até 21:00) e domingo M (desde 06:00), então aparece um aviso grave com: "Lei: 11 h de descanso entre jornadas (CLT art. 66). João: 9 h (sáb 21:00 → dom 06:00)", o risco e o texto de que não é parecer jurídico. A mudança é salva.
- **RF-16**
  - Dado um dia marcado como férias, quando o admin põe turno nesse dia, então a mudança é recusada com o motivo.
  - Dado um funcionário desligado no dia 20, quando o admin põe turno no dia 22, então é recusada.
- **RF-18 / RF-24**
  - Dado dezembro de 2026, quando o limite semanal é checado, então a semana até 15/12 usa 44 h e a partir de 16/12 usa 42 h.
  - Dada uma 12x36 com 16 plantões de 12 h num mês de 31 dias, então aparece o excedente em horas em relação à média do mês.
- **RF-19**
  - Dado o último dia de janeiro com turno até 21:00, quando 1º de fevereiro começa às 05:00, então o aviso de interjornada aparece em fevereiro.
- **RF-21 / RF-22 / RF-23**
  - Dados 7 dias seguidos de trabalho, então aparece aviso grave de mais de 6 dias seguidos; com 6, não aparece.
  - Dada uma semana com 1 folga, então aparece aviso grave de menos de 2 repousos.
- **RF-25**
  - Dado um turno de 8 h com intervalo de 30 min, então aparece aviso grave de intervalo.
- **RF-26**
  - Dada uma empresa de comércio, quando um funcionário passa 3 semanas seguidas sem domingo de folga, então aparece aviso grave; numa empresa que não é de comércio, só aparece atenção após 4 semanas.
- **RF-27 / RF-31**
  - Dado João trabalhando no feriado de quarta, quando não há folga de feriado marcada na mesma semana, então aparece aviso grave e o saldo de João fica em 1.
  - Quando o admin marca "folga de feriado" na sexta da mesma semana, então o aviso some e o saldo volta a 0.
  - Dado um feriado num dia de folga do funcionário, então o saldo não muda.
  - Dada uma 12x36, quando o funcionário trabalha no feriado, então não gera folga devida.
- **RF-29 / RF-30**
  - Dadas 3 pessoas no turno M com café às 08, 09 e 10, quando o rascunho é gerado, então cada faixa recebe 1 pessoa.
  - Dada cobertura mínima de 2 no M com 2 pessoas escaladas, quando as duas ficam com café às 09:00, então aparece atenção para esse horário.
- **RF-32 / RF-33**
  - Dado Bruno com 3 feriados trabalhados no ano e Ana com 1, quando o sistema sugere o próximo feriado, então Ana vem antes de Bruno.
  - Dado um saldo inicial de 2 informado para Carla, então o saldo dela mostra 2 antes de qualquer feriado no sistema.
- **RF-34**
  - Dado o aviso de interjornada de sábado para domingo marcado como conhecido para os frentistas com o motivo "acordo entre os frentistas", quando o mês seguinte é gerado, então o aviso aparece recolhido e a publicação não pede confirmação para ele.
  - Dado um aviso conhecido desfeito, quando o admin publica, então a confirmação volta a pedir esse aviso.
  - Dado um motivo vazio, quando o admin marca como conhecido, então é recusado.
- **RF-35**
  - Dado um rascunho com 2 avisos graves não conhecidos, quando o admin publica, então vê os 2 e precisa confirmar; a versão guarda quem publicou, quando e os 2 avisos.
  - Dada uma escala publicada, quando alguém tenta alterar um dia, então a escala está somente leitura.
- **RF-36 / RF-37**
  - Dado um gestor do setor A, quando tenta ver, gerar, editar ou publicar a escala do setor B pelo identificador, então recebe "não encontrado".
  - Dado um gestor, então os itens turnos, padrões, feriados, coberturas e configurações da escala não aparecem como editáveis para ele.
- **RF-38**
  - Dada uma empresa `SUSPENDED`, quando o admin tenta gerar, editar ou publicar, então é recusado com a mensagem de assinatura suspensa, e a escala continua visível.

## 8. Requisitos não funcionais

- **Resposta da grade:** a revalidação depois de uma mudança aparece em menos de 1 s para um setor de até 50 funcionários num mês de 31 dias.
- **Isolamento:** empresa por sessão, gestor só nos seus setores, "não encontrado" fora do escopo (visão §3 e §8.4).
- **Auditoria:** publicação, avisos marcados como conhecidos (e desfeitos), saldo inicial de feriados e mudanças de atribuição registram autor e data.
- **Datas:** tudo no fuso `America/Sao_Paulo`; turnos que atravessam a meia-noite e a hora noturna reduzida calculados com início e fim reais.
- **Lei com vigência:** nenhum limite legal fixo; a lei de cada data vem da política vigente.
- **Concorrência:** duas pessoas editando o mesmo rascunho não sobrescrevem uma à outra sem aviso.
- **Violações não são guardadas:** são recalculadas sempre; só a publicação guarda a lista de avisos ativos.

## 9. UI/UX e acessibilidade

- **Diretrizes:** seguir o visual das telas existentes (Estrutura, Funcionários). A grade é a tela principal: uma célula por dia com o código do turno, a folga ou a ausência; feriados e domingos destacados; cores por severidade sempre acompanhadas de ícone e texto (nunca só cor).
- **Painel de problemas:** agrupado por severidade, cada item leva à célula. Avisos conhecidos ficam num grupo recolhido.
- **Estados:** carregando, vazio (setor sem funcionários, mês sem rascunho com o botão "Gerar rascunho"), erro, sucesso; escala publicada com selo de somente leitura, data e nome de quem publicou.
- **Acessibilidade:**
  - a grade é navegável por setas, com seleção por Shift e aplicação por teclado;
  - cada célula tem nome acessível com funcionário, data e valor;
  - avisos são anunciados a leitores de tela sem interromper a digitação;
  - contraste WCAG AA.
- **Celular:** configuração e grade priorizam o computador. No celular, a grade rola na horizontal com a coluna de nomes fixa, e o botão "Selecionar vários" marca do primeiro ao último dia tocado, sem precisar do Shift.

## 10. Fora do escopo

- Alterar escala publicada com motivo e nova versão, notificações de escala publicada ou alterada, visão da escala pelo funcionário e exportação em PDF/Excel: próximo PRD.
- Parâmetros da convenção coletiva por empresa (visão §5): nesta entrega vale o padrão da CLT, e feriado na 12x36 conta como compensado.
- Turno partido e a configuração `allowSplitShift`: PRD futuro (o piloto não usa).
- Cadastro de ausências com anexo e aprovação (atestado, férias): PRD de ausências. Nesta entrega a ausência é marcada direto na grade.
- Arrastar e soltar na grade.
- Sugestão automática da escala inteira (solver), escala-base replicável, trocas entre funcionários, empréstimo entre setores e aprovação em dois níveis (fase 2).
- Importação de funcionários por planilha: PRD próprio.
- Qualquer valor em R$ (visão §10.1).

## 11. Dependências e premissas

| Tipo | Descrição | Responsável |
|---|---|---|
| Dependência | Cadastros prontos: unidades, setores, funcionários com vínculo e histórico de setor, gestores com escopo, política da lei com vigência | Feito (PR #3) |
| Dependência | Calendário de feriados nacionais dos anos de uso (2026 a 2028) | Time |
| Dependência | Feriados municipais de Recife e a escala de uma semana real do Posto Itobi, para validar o padrão de 14 dias | Posto Itobi |
| Premissa | Cada funcionário tem no máximo uma atribuição de padrão vigente por data | — |
| Premissa | A escala é montada por setor e mês; um funcionário aparece na escala do setor em que está em cada dia | — |
| Premissa | Ausências marcadas na grade valem só para aquela escala até existir o cadastro de ausências | — |

## 12. Riscos

| Risco | Impacto | Mitigação |
|---|---|---|
| Regra legal mal interpretada (média mensal, art. 4º §3º retificado, domingo na 12x36) | Alto | Fonte em cada aviso, texto de "não é parecer jurídico", testes tabelados, conferir o texto oficial antes da techspec (questões em aberto) |
| Grade lenta com revalidação a cada mudança | Médio | Meta de 1 s com 50 funcionários; medir com um caso de carga |
| Padrão do posto não reproduzido fielmente | Alto | Critério de aceitação com o ciclo de 14 dias real; validar com o posto antes de publicar o primeiro mês |
| Funcionário transferido no meio do mês aparecendo em dois setores | Médio | Premissa explícita e critério de aceitação na techspec |
| Excesso de avisos faz o admin ignorar todos | Médio | Avisos conhecidos e severidade clara; atenção não pede confirmação |

## 13. Questões em aberto

- [ ] Fórmula da média semanal no mês (Portaria 2.041, arts. 3º e 8º): fontes secundárias lidas em 23/12/2026 confirmam o mês-calendário e o limite × dias ÷ 7, como no código. Falta conferir no DOU (time).
- [ ] Redação retificada do art. 4º §3º (repouso dentro de 6 dias seguidos) e se a regra do domingo vale para a 12x36 (liminar no STF): conferir (time).
- [ ] Base legal da folga de feriado "na mesma semana" (decisão de 22/12/2026); a Lei 605/49 não fixa prazo: confirmar com o contador do piloto.
- [ ] Funcionário transferido no meio do mês: aparece nas duas escalas, cada uma só nos seus dias? (Proposta: sim; confirmar.)
- [ ] Quantos frentistas há em cada equipe e quais feriados municipais o posto usa (Posto Itobi).

## 14. Notas para a techspec

- Modelo da visão §5: `Shift` com variante por tipo de dia e `breakSlots`; `SchedulePattern` com posições de código de turno ou folga e `anchorDate`; atribuição com ajustes por posição; `MonthlySchedule` (`DRAFT`/`PUBLISHED`) com `DayAssignment` como fonte da verdade.
- Motor `validate(schedule, context)` com uma `ScheduleRule` por regra, contexto com os 6 dias anteriores, feriados e lei por data (`EffectiveRulesResolver`, que hoje só tem a `LaborPolicy`).
- Avisos conhecidos: chave por regra + funcionários (+ padrão?), avaliar.
- Publicação guarda o snapshot dos avisos ativos; versões N+1 ficam para o próximo PRD, mas o modelo já deve prevê-las (`SUPERSEDED`).
- Feriados nacionais carregados por migration ou job anual; o feriado nacional móvel (Sexta-feira Santa) é calculado pela Páscoa; Carnaval e Corpus Christi são ponto facultativo nacional e só entram se a empresa ou o município cadastrar.
- Concorrência do rascunho: ETag/If-Match por célula ou por escala.
- Hora noturna (22:00–05:00, 52min30s) já entra nos totais.
