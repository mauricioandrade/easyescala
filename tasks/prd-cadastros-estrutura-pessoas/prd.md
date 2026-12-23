# PRD: Cadastros de estrutura e pessoas

| Campo | Valor |
|---|---|
| Slug | `cadastros-estrutura-pessoas` |
| Status | Aprovado |
| Data | 2026-12-21 |
| Responsável | Mauricio |

## 1. Visão geral

Esta entrega permite que o admin da empresa organize a empresa em unidades e setores, cadastre os funcionários que vão aparecer na escala e convide gestores com acesso só aos setores deles. O funcionário pode ser convidado para entrar no sistema. Também passa a valer o limite de funcionários ativos do plano. Sem estes cadastros não existe escala: é a próxima base que o Posto Itobi precisa para o piloto.

## 2. Problema

Depois da Fundação, a empresa existe e o admin consegue entrar, mas não há nada para escalar:
- **Sem pessoas:** não dá para cadastrar funcionários. A escala é montada por funcionário e por setor (visão §4).
- **Sem estrutura:** a empresa só tem a unidade e o setor padrão. Empresas médias (rede de lojas, hospital, indústria) precisam de várias unidades e setores.
- **Sem delegação:** só o admin acessa. Empresas médias precisam de alguém que cuide só da sua parte, sem ver o resto (visão §3, "Gestor e escopo de acesso").
- **Sem controle comercial do tamanho:** a cobrança é por funcionário ativo, mas a contagem ainda é zero e o limite do plano não é aplicado (visão §6.7).

## 3. Metas e métricas de sucesso

| Meta | Métrica | Valor atual | Alvo |
|---|---|---|---|
| Piloto cadastrado rápido | Tempo para o admin do Posto Itobi cadastrar os 8 frentistas, sem ajuda | Não existe (sem cadastro) | Menos de 15 minutos |
| Nenhum vazamento entre setores | Endpoints com dados de setor cobertos por teste "gestor do setor A contra o setor B" que passa | 0 | 100% (critério de pronto) |
| Limite do plano respeitado | Casos testados em que um cadastro manual ou readmissão passaria do limite de funcionários ativos | Limite não aplicado | 100% dos casos bloqueados |
| Convites que funcionam sem suporte | Convites de gestor e de funcionário aceitos sem reenvio nem suporte | Não existe | Ao menos 90% (acompanhado no piloto) |

## 4. Usuários

| Persona | Descrição | O que precisa |
|---|---|---|
| Admin da empresa (`COMPANY_ADMIN`) | Dono ou gerente da empresa cliente | Montar unidades e setores, cadastrar funcionários, convidar gestores e funcionários, saber quanto do plano já usou |
| Gestor (`MANAGER`) | Quem cuida de um ou mais setores (ex.: coordenadora da UTI, encarregado da pista) | Cadastrar e manter os funcionários dos seus setores e convidá-los, sem ver os outros setores |
| Funcionário (`EMPLOYEE`) | Quem trabalha na escala (ex.: frentista) | Entrar no sistema e conferir os próprios dados, enquanto a escala ainda não existe |
| Platform admin | O dono do EasyEscala | Ver a contagem real de funcionários ativos de cada empresa para emitir a cobrança |

## 5. Histórias de usuário

- **US-01**: Como admin da empresa, quero cadastrar, editar e arquivar unidades, para refletir as filiais da empresa.
- **US-02**: Como admin da empresa, quero cadastrar, editar e arquivar setores dentro de cada unidade, porque a escala é montada por setor.
- **US-03**: Como admin ou gestor, quero cadastrar um funcionário com os dados que a lei usa (CPF, admissão, cargo, jornada contratual, insalubre, hipersuficiente), para que ele apareça na escala.
- **US-04**: Como admin ou gestor, quero listar, buscar e editar os funcionários a que tenho acesso, para manter o cadastro em dia.
- **US-05**: Como admin ou gestor, quero transferir um funcionário de setor com data de início, guardando o histórico, para que a escala de cada setor fique certa.
- **US-06**: Como admin ou gestor, quero registrar o desligamento de um funcionário com data e readmiti-lo depois, sem perder o histórico.
- **US-07**: Como admin da empresa, quero convidar gestores e escolher os setores de cada um, e mudar esses setores depois, para dividir o trabalho.
- **US-08**: Como gestor, quero ver e mexer só nos funcionários dos meus setores, para cuidar da minha parte sem acesso ao resto.
- **US-09**: Como admin ou gestor, quero convidar um funcionário que tem e-mail para entrar no sistema.
- **US-10**: Como funcionário, quero entrar e ver os meus dados e saber que a escala ainda não foi publicada.
- **US-11**: Como admin da empresa, quero ser avisado quando estiver perto do limite de funcionários do plano, e entender por que não consigo cadastrar mais quando passar dele.
- **US-12**: Como platform admin, quero ver a contagem real de funcionários ativos de cada empresa, para emitir a cobrança.

## 6. Fluxos principais

### Fluxo 1: montar a estrutura
1. O admin abre "Estrutura" e vê a unidade e o setor padrão criados na Fundação.
2. Renomeia o padrão ou cria novas unidades (nome, UF, município) e, em cada unidade, setores (nome).
3. As unidades e os setores aparecem nas listas e passam a estar disponíveis no cadastro de funcionários e de gestores.

**Caminhos alternativos e erros:** nome repetido (unidade na empresa, setor na mesma unidade): recusado com mensagem. Arquivar unidade ou setor com funcionário ativo: recusado, com a quantidade de funcionários que impedem. Arquivar a última unidade ou o último setor ativo: recusado.

### Fluxo 2: cadastrar funcionário
1. O admin (ou o gestor, só nos seus setores) abre "Funcionários" e clica em "novo funcionário".
2. Informa nome, CPF, e-mail (opcional), cargo, data de admissão, setor, jornada contratual semanal, insalubre e hipersuficiente.
3. O funcionário é criado e passa a contar como ativo (e no limite do plano) a partir da data de admissão.
4. Opcionalmente, se tiver e-mail, o admin ou o gestor envia o convite (já no cadastro ou depois, pelo detalhe).

**Caminhos alternativos e erros:**
- CPF com dígito verificador inválido ou já cadastrado na empresa: recusado. Se o CPF for de um funcionário desligado, a mensagem indica a readmissão (Fluxo 4).
- E-mail inválido, ou já usado por outro funcionário ativo da empresa: recusado.
- Jornada contratual acima do limite semanal da lei vigente na data: o sistema **avisa e salva** (regra trabalhista avisa, não impede).
- Empresa que passaria do limite de funcionários ativos na data de admissão: cadastro bloqueado com "seu plano permite N funcionários; fale com o suporte".
- Gestor escolhendo setor fora do seu escopo: o setor nem aparece; se forçado, recusado como inexistente.

### Fluxo 3: transferir de setor
1. No detalhe do funcionário, o admin ou o gestor escolhe "transferir", o setor de destino e a data de início.
2. A partir da data, o funcionário pertence ao novo setor. O histórico guarda de/para, data de início, autor e quando foi registrado.

**Caminhos alternativos e erros:** gestor só transfere entre setores do seu escopo; para qualquer outro setor, só o admin. Data de início anterior à admissão ou no passado: recusada. Uma transferência futura ainda não iniciada pode ser cancelada.

### Fluxo 4: desligar e readmitir
1. No detalhe do funcionário, o admin ou o gestor registra o desligamento com a data (pode ser futura).
2. Até a data, o funcionário continua ativo. Depois dela, deixa de contar no limite, some da lista padrão (fica no filtro "desligados"), perde o acesso ao sistema e os convites pendentes dele são cancelados.
3. Um desligamento que ainda não começou pode ser cancelado.
4. Para readmitir, o admin ou o gestor abre o funcionário desligado, informa a nova data de admissão e o setor. Um novo vínculo é registrado; os anteriores ficam no histórico.

**Caminhos alternativos e erros:** data de desligamento anterior à admissão: recusada. Readmissão com nova admissão anterior ao último desligamento: recusada. Readmissão com a empresa no limite: bloqueada com a mesma mensagem do cadastro.

### Fluxo 5: convidar gestor
1. O admin informa nome, e-mail e ao menos um setor.
2. O convite segue o mesmo processo da Fundação (link de uso único, 72 h, aceite dos termos, conta existente não cria senha nova).
3. Ao aceitar, o gestor entra e vê só os setores atribuídos.
4. O admin pode mudar os setores de um gestor, reenviar ou cancelar o convite, desativar e reativar o gestor.

**Caminhos alternativos e erros:** e-mail que já tem acesso à empresa como admin ou gestor: recusado com mensagem. Mudança de setores vale na próxima ação do gestor. Setor arquivado sai do escopo de todos os gestores.

### Fluxo 6: convidar funcionário e primeiro acesso
1. No detalhe de um funcionário ativo com e-mail, o admin ou o gestor clica em "convidar".
2. O funcionário aceita o convite (mesmo processo da Fundação) e entra.
3. Vê os próprios dados só para leitura (nome, cargo, setor, unidade) e o aviso "sua escala ainda não foi publicada".

**Caminhos alternativos e erros:** funcionário sem e-mail: botão indisponível, com a explicação. Trocar o e-mail de um funcionário com convite pendente cancela o convite. Funcionário desligado não pode ser convidado.

## 7. Requisitos funcionais

| ID | Requisito | Entradas | Saídas / ações | História | Prioridade |
|---|---|---|---|---|---|
| RF-01 | O admin deve criar e editar unidades | Nome, UF, município | Unidade criada ou alterada | US-01 | Must |
| RF-02 | O admin deve criar e editar setores dentro de uma unidade | Unidade, nome | Setor criado ou alterado | US-02 | Must |
| RF-03 | O sistema deve recusar nome de unidade repetido na empresa e nome de setor repetido na mesma unidade | Nome | Recusa com mensagem | US-01, US-02 | Must |
| RF-04 | O admin deve arquivar e reativar unidades e setores; arquivar é recusado se houver funcionário ativo (no setor ou em setores da unidade) ou se for a última unidade ou o último setor ativo | Unidade ou setor | Arquivado (some das listas e das escolhas, fica no histórico) ou recusa com o motivo | US-01, US-02 | Must |
| RF-05 | Arquivar um setor deve retirá-lo do escopo de todos os gestores | Setor arquivado | Gestores perdem o acesso a ele; registro da mudança | US-02, US-07 | Must |
| RF-06 | O admin e o gestor (só nos seus setores) devem cadastrar funcionários | Nome, CPF, e-mail (opcional), cargo, data de admissão, setor, jornada contratual semanal em horas, insalubre, hipersuficiente | Funcionário criado; ativo a partir da data de admissão | US-03 | Must |
| RF-07 | O CPF deve ter dígito verificador válido e ser único na empresa | CPF | Recusa com o motivo; se for de desligado, indica a readmissão | US-03 | Must |
| RF-08 | O e-mail do funcionário, se informado, deve ser válido e não pode estar em uso por outro funcionário ativo da empresa | E-mail | Recusa com o motivo | US-03 | Must |
| RF-09 | Jornada contratual acima do limite semanal da lei vigente na data deve gerar aviso, sem impedir salvar | Jornada contratual | Funcionário salvo + aviso com a fonte legal | US-03 | Must |
| RF-10 | O admin e o gestor devem listar os funcionários a que têm acesso, com busca por nome ou CPF e filtros por unidade, setor e situação (ativos, desligados) | Busca, filtros, página | Lista paginada com nome, CPF mascarado, cargo, setor, situação e acesso ao app (sem convite, convidado, ativo) | US-04 | Must |
| RF-11 | O admin e o gestor devem editar os dados de um funcionário a que têm acesso | Campos do RF-06, exceto setor | Funcionário alterado | US-04 | Must |
| RF-12 | O admin e o gestor devem transferir um funcionário de setor com data de início a partir de hoje; o gestor só entre setores do seu escopo | Setor de destino, data de início | Transferência registrada (de/para, data de início, autor, data do registro) | US-05 | Must |
| RF-13 | Uma transferência futura ainda não iniciada deve poder ser cancelada | Transferência | Transferência cancelada, registrada no histórico | US-05 | Should |
| RF-14 | O detalhe do funcionário deve mostrar o histórico de setores e de vínculos (admissões e desligamentos) | Funcionário | Histórico em ordem cronológica | US-05, US-06 | Must |
| RF-15 | O admin e o gestor devem registrar o desligamento com data (atual, passada ou futura, nunca antes da admissão) | Data de desligamento | Funcionário deixa de ser ativo depois da data | US-06 | Must |
| RF-16 | Depois da data de desligamento, o funcionário deve perder o acesso ao sistema e ter os convites pendentes cancelados | Data alcançada | Acesso encerrado, convites `REVOKED` | US-06 | Must |
| RF-17 | Um desligamento que ainda não começou deve poder ser cancelado | Desligamento futuro | Funcionário segue ativo; registro no histórico | US-06 | Should |
| RF-18 | O admin e o gestor devem readmitir um funcionário desligado com nova data de admissão (posterior ao último desligamento) e setor | Data de admissão, setor | Novo vínculo; funcionário volta a ser ativo | US-06 | Must |
| RF-19 | Cadastro e readmissão devem ser bloqueados quando o número de funcionários ativos na data de admissão (contando as admissões futuras já cadastradas até essa data) chegaria acima do limite do plano | Limite, contagem, data de admissão | Recusa com "seu plano permite N funcionários; fale com o suporte" | US-11 | Must |
| RF-20 | O limite nunca deve bloquear editar, transferir, desligar, consultar nem convidar funcionários já cadastrados | Qualquer dessas ações acima do limite | Ação concluída normalmente | US-11 | Must |
| RF-21 | O admin e o gestor devem ver a contagem de funcionários ativos da empresa e o limite do plano, com aviso a partir de 90% do limite | Contagem, limite | Indicador "N de M funcionários" e aviso a partir de 90% | US-11 | Must |
| RF-22 | A contagem de funcionários ativos mostrada ao platform admin deve ser a contagem real | Funcionários da empresa | Número na lista de empresas | US-12 | Must |
| RF-23 | O admin deve convidar gestores com nome, e-mail e ao menos um setor | Nome, e-mail, setores | Convite `PENDING` com o papel de gestor | US-07 | Must |
| RF-24 | O admin deve listar os gestores com setores e situação, mudar os setores, reenviar e cancelar convites, desativar e reativar gestores | Gestor, setores | Gestor alterado; mudanças de setor registradas (autor, data, de/para) | US-07 | Must |
| RF-25 | Convite para e-mail que já tem acesso à empresa como admin ou gestor deve ser recusado | E-mail | Recusa com mensagem | US-07 | Must |
| RF-26 | O gestor só deve ver, cadastrar, editar, transferir, desligar, readmitir e convidar funcionários dos seus setores; fora dele, o recurso é tratado como inexistente | Qualquer requisição do gestor | Dados de outros setores nunca aparecem | US-08 | Must |
| RF-27 | O gestor não deve acessar unidades, setores (além de ver os seus), outros gestores nem os admins | Requisição do gestor | Recusa como inexistente; itens fora do papel não aparecem no menu | US-08 | Must |
| RF-28 | O admin e o gestor devem convidar, reenviar e cancelar o convite de um funcionário ativo com e-mail | Funcionário | Convite `PENDING` com o papel de funcionário, ligado ao cadastro | US-09 | Must |
| RF-29 | Trocar o e-mail de um funcionário com convite pendente deve cancelar o convite | Novo e-mail | Convite `REVOKED` | US-09 | Should |
| RF-30 | O funcionário logado deve ver só os próprios dados, para leitura, e o aviso de escala não publicada | Login do funcionário | Nome, cargo, setor, unidade e aviso | US-10 | Must |
| RF-31 | A mesma pessoa pode ser gestor e funcionário da mesma empresa (cadastro de funcionário ligado ao mesmo usuário), e acessa as duas coisas com um login | Gestor que trabalha na escala | Área do gestor + os próprios dados de funcionário | US-07, US-10 | Should |
| RF-32 | Empresa `SUSPENDED` continua somente leitura para todas as ações desta entrega | Requisição de alteração | Recusa com "assinatura suspensa, fale com o suporte" | US-11 | Must |

### Critérios de aceitação

- **RF-01 / RF-02**
  - Dado uma empresa recém-criada, quando o admin cria a unidade "Filial Centro" com UF e município e nela o setor "Caixa", então ambos aparecem nas listas e no cadastro de funcionário.
- **RF-03**
  - Dado uma unidade com o setor "Pista", quando o admin cria outro "Pista" na mesma unidade, então é recusado; em outra unidade, é aceito.
- **RF-04**
  - Dado um setor com 2 funcionários ativos, quando o admin tenta arquivá-lo, então é recusado com "há 2 funcionários ativos neste setor".
  - Dado o único setor ativo da empresa, quando o admin tenta arquivá-lo, então é recusado.
  - Dado um setor arquivado, quando o admin abre o cadastro de funcionário, então ele não aparece entre os setores; quando o admin o reativa, volta a aparecer.
- **RF-05**
  - Dado um gestor com os setores A e B, quando o admin arquiva B, então o gestor passa a ver só A.
- **RF-06**
  - Dado dados válidos com admissão hoje, quando o admin salva, então o funcionário aparece na lista como ativo e a contagem de ativos sobe 1.
  - Dado admissão daqui a 10 dias, quando o admin salva, então o funcionário aparece como "admissão futura", a contagem de ativos não muda hoje e sobe 1 na data de admissão.
- **RF-07**
  - Dado um CPF com dígito verificador inválido, quando salvo, então é recusado com o motivo.
  - Dado um CPF de funcionário desligado da mesma empresa, quando alguém tenta cadastrá-lo de novo, então é recusado com a indicação de readmitir.
  - Dado o mesmo CPF em duas empresas diferentes, quando cada uma cadastra, então os dois cadastros são aceitos.
- **RF-08**
  - Dado um e-mail já usado por outro funcionário ativo da empresa, quando salvo, então é recusado.
- **RF-09**
  - Dado hoje (limite de 42 h semanais vigente desde 2026-12-16), quando o admin salva uma jornada contratual de 43 h, então o funcionário é salvo e aparece um aviso explicando o limite, o valor informado e a fonte; com 42 h, não há aviso.
  - Dado uma admissão em 2028-01-10 (limite de 40 h vigente desde 2027-12-16), quando o admin salva 42 h, então aparece o aviso: o limite usado é o da data de admissão, se futura, ou o de hoje.
- **RF-10**
  - Dado 30 funcionários, quando o admin busca por parte do nome, então só aparecem os que batem. O CPF aparece mascarado na lista.
  - Dado um funcionário desligado, quando a lista abre no filtro padrão, então ele não aparece; no filtro "desligados", aparece.
- **RF-12**
  - Dado um funcionário no setor A, quando o admin o transfere para B com início amanhã, então hoje ele aparece em A e, a partir de amanhã, em B; o histórico mostra a transferência.
  - Dado um gestor dos setores A e B, quando tenta transferir para C, então C não aparece como opção e, se forçado, é recusado como inexistente.
  - Dado uma data de início no passado, quando enviada, então é recusada.
- **RF-15 / RF-16**
  - Dado um funcionário com acesso ao app, quando é desligado com data de hoje, então a contagem de ativos cai 1 a partir de amanhã, e a partir de amanhã ele não consegue mais entrar.
  - Dado um desligamento com data futura, até essa data, então o funcionário segue ativo e consegue entrar.
  - Dado um funcionário desligado sem outro vínculo ativo, quando tenta entrar, então o login é recusado com "Seu acesso ao EasyEscala foi encerrado. Fale com a sua empresa." (decisão de 22/12/2026).
- **RF-17**
  - Dado um desligamento marcado para a semana que vem, quando o admin o cancela, então o funcionário segue ativo e o histórico registra o cancelamento.
- **RF-18**
  - Dado um funcionário desligado em 2026-06-30, quando o admin o readmite com admissão em 2026-09-01, então ele volta a ser ativo e o histórico mostra os dois vínculos.
  - Dado uma nova admissão antes de 2026-06-30, quando enviada, então é recusada.
- **RF-19 / RF-20**
  - Dado uma empresa com limite 10 e 10 funcionários ativos, quando o admin tenta cadastrar ou readmitir, então recebe "seu plano permite 10 funcionários; fale com o suporte" e nada é criado.
  - Dado a mesma empresa, quando o admin edita, transfere, desliga ou convida um funcionário existente, então a ação funciona.
  - Dado limite 10, 9 ativos hoje e 1 admissão futura já cadastrada para daqui a 5 dias, quando o admin cadastra alguém com admissão daqui a 10 dias, então é bloqueado (seriam 11 ativos nessa data). Dado limite 10 e 8 ativos hoje sem admissões futuras, quando cadastra alguém com admissão futura, então é aceito.
  - Dado uma empresa que ficou acima do limite porque o platform admin o reduziu, quando o admin consulta e edita, então tudo funciona; só cadastro e readmissão ficam bloqueados.
- **RF-21**
  - Dado limite 10 e 9 funcionários ativos, quando o admin ou um gestor entra, então vê "9 de 10 funcionários" com o aviso de que está perto do limite. Com 8, vê o indicador sem o aviso.
- **RF-22**
  - Dado uma empresa com 7 ativos e 2 desligados, quando o platform admin abre a lista de empresas, então vê 7.
- **RF-23 / RF-25**
  - Dado um e-mail sem acesso à empresa, quando o admin convida como gestor do setor A, então o convite fica `PENDING`; ao aceitar, o gestor vê só os funcionários de A.
  - Dado um e-mail que já é admin da empresa, quando o admin tenta convidá-lo como gestor, então é recusado.
  - Dado um convite sem nenhum setor, quando enviado, então é recusado.
- **RF-24**
  - Dado um gestor do setor A com sessão aberta, quando o admin troca o escopo para B, então na próxima ação o gestor vê só B, e o histórico registra a mudança.
  - Dado um gestor ativo, quando o admin o desativa, então a próxima ação dele leva ao login e ele não entra mais nessa empresa.
- **RF-26 / RF-27**
  - Dado um gestor do setor A, quando tenta ler, editar, transferir, desligar, readmitir ou convidar um funcionário do setor B pelo identificador, então recebe a mesma resposta de "não encontrado" de um recurso inexistente.
  - Dado um gestor, quando tenta criar setor, listar gestores ou convidar admin, então é recusado e esses itens não aparecem no menu.
- **RF-28**
  - Dado um funcionário ativo com e-mail, quando o gestor do setor dele o convida, então o convite fica `PENDING`; ao aceitar, o funcionário entra e vê os próprios dados.
  - Dado um funcionário sem e-mail, quando o admin abre o detalhe, então "convidar" está indisponível com a explicação.
- **RF-29**
  - Dado um convite pendente, quando o e-mail do funcionário é trocado, então o link antigo deixa de funcionar.
- **RF-30**
  - Dado um funcionário logado, quando tenta abrir dados de outro funcionário ou listas da empresa, então recebe "não encontrado"; na tela inicial vê nome, cargo, setor, unidade e "sua escala ainda não foi publicada".
- **RF-31**
  - Dado um gestor que também tem cadastro de funcionário ligado ao seu usuário, quando entra, então vê a área de gestor e consegue abrir os próprios dados de funcionário.
- **RF-32**
  - Dado uma empresa `SUSPENDED`, quando o admin tenta cadastrar funcionário, criar setor ou convidar gestor, então recebe "assinatura suspensa, fale com o suporte", mas consegue consultar tudo.

## 8. Requisitos não funcionais

- **Isolamento (crítico):** além do isolamento por empresa da Fundação, todo acesso a funcionário é filtrado pelos setores do usuário (admin: todos; gestor: os seus; funcionário: só ele). O setor vindo da tela nunca é aceito sem checar contra esse escopo. Fora do escopo, a resposta é igual à de recurso inexistente. Cada funcionalidade tem teste "gestor do setor A contra o setor B" (meta da seção 3).
- **Privacidade (LGPD):** CPF mascarado em listas e nunca completo em logs; CPF completo só no detalhe e na edição para quem tem acesso. Nada de dado de funcionário em logs além do identificador.
- **Auditoria:** histórico de transferências, vínculos (admissão, desligamento, readmissão e cancelamentos), mudanças de escopo de gestor, convites (criado, reenviado, cancelado, aceito) e desativação de gestores, sempre com autor e data.
- **Nada é apagado:** unidades e setores são arquivados; funcionários desligados ficam guardados com o histórico.
- **Regras com vigência:** o limite semanal usado no aviso de jornada contratual vem da regra vigente na data, nunca de um valor fixo (domain.md §3).
- **Datas:** desligamento, transferência e contagem de ativos calculados no fuso `America/Sao_Paulo`; a virada do dia não pode contar o funcionário duas vezes nem deixar de contá-lo.
- **Contagem derivada:** o número de funcionários ativos é sempre calculado, nunca digitado nem guardado (visão §4.1).
- **Desempenho:** lista de funcionários paginada; uma empresa de até 1.000 funcionários abre a lista e a busca sem demora perceptível.

## 9. UI/UX e acessibilidade

- **Diretrizes:** seguir o visual base definido na Fundação. Telas novas: estrutura (unidades e setores), lista de funcionários, cadastro/edição de funcionário, detalhe do funcionário (dados, histórico de setores e vínculos, acesso ao app, ações de transferir, desligar, readmitir, convidar), gestores (lista, convite, edição de setores), tela inicial do funcionário. Indicador "N de M funcionários" visível ao admin. O menu mostra só o que o papel permite.
- **Empresa pequena:** com 1 unidade e 1 setor, o cadastro de funcionário já vem com o setor preenchido e a empresa nem precisa abrir a tela de estrutura (visão §4.4).
- **Estados:** toda lista e tela tem carregando, vazio, erro e sucesso. Ex.: lista de funcionários vazia com "cadastrar o primeiro funcionário"; gestor sem setor ativo com "você ainda não tem setores atribuídos, fale com o administrador".
- **Mensagens:** português simples, dizendo o que fazer. Aviso de jornada contratual com o que a lei pede, o valor informado e a fonte, sem parecer consultoria jurídica.
- **Celular:** tela inicial do funcionário, convite e login funcionam bem no celular. As telas do admin e do gestor funcionam no celular, com prioridade para o computador.
- **Acessibilidade:** navegação completa por teclado, contraste WCAG AA, rótulos em todos os campos, erros de formulário anunciados a leitores de tela e ligados ao campo, máscara de CPF que não atrapalha leitor de tela.

## 10. Fora do escopo

- Importação de funcionários por planilha (visão §6.6): PRD próprio, depois que turnos e padrões de escala existirem, porque a planilha os referencia.
- Turnos, padrões de escala, atribuição de padrão ao funcionário, feriados, convenção coletiva e configurações da empresa para a escala (início da semana, turno partido): PRD de configuração da escala.
- Montar, ver e publicar escala; atestados; exportação.
- Funcionário em mais de um setor ao mesmo tempo e empréstimo entre setores (fase 2).
- Aprovação em dois níveis e gestores com permissões diferentes entre si (fora do MVP, visão §3).
- Funcionário editar os próprios dados.
- Transferência ou desligamento com data no passado para corrigir histórico.
- Contagem de funcionários por unidade/setor para cobrança diferenciada.

## 11. Dependências e premissas

| Tipo | Descrição | Responsável |
|---|---|---|
| Dependência | Fundação pronta: convite, login, troca de empresa, assinatura com limite e status, somente leitura em `SUSPENDED` | Feito (PRs #1 e #2) |
| Premissa | Cada funcionário pertence a um setor por vez (visão §3) | — |
| Premissa | Funcionário ativo = já admitido (data de admissão alcançada) e não desligado; quem não tem acesso ao app também conta (visão §6.7, refinada em 21/12/2026) | — |
| Premissa | O mecanismo de convite da Fundação serve para gestor e funcionário sem mudança de comportamento | — |
| Premissa | Cargo é texto livre nesta entrega (decidido em 21/12/2026); a lista sugere os cargos já usados na empresa para evitar grafias diferentes | — |

## 12. Riscos

| Risco | Impacto | Mitigação |
|---|---|---|
| Gestor vê funcionário de outro setor | Alto | Filtro por escopo em todo acesso + teste obrigatório gestor A contra setor B por funcionalidade |
| Contagem de ativos errada na virada do dia (desligamento ou readmissão) | Médio | Datas no fuso fixo, `Clock` controlado nos testes, testes nas viradas |
| Admin cadastra CPF errado e precisa corrigir | Baixo | CPF editável enquanto houver acesso (valida dígito e unicidade de novo) |
| Limite reduzido pelo platform admin deixa empresa acima do limite | Médio | Só cadastro e readmissão bloqueiam; nada existente é afetado (RF-20) |
| Gestor removido de um setor perde trabalho em andamento | Baixo | Mudança de escopo é registrada e o admin vê o histórico |

## 13. Questões em aberto

Respondidas em 21/12/2026:
- [x] Funcionário com admissão futura só conta como ativo a partir da data de admissão (RF-06, RF-19).
- [x] O gestor também vê o indicador e o aviso de 90% do limite (RF-21).
- [x] O Posto Itobi tem 8 frentistas (meta da seção 3).
- [x] Cargo fica como texto livre, com sugestão dos cargos já usados na empresa; lista cadastrada por empresa só se um relatório ou regra por cargo precisar (decisão delegada ao Claude).

Nenhuma questão em aberto.

## 14. Notas para a techspec

- Visão §3 e api.md §7: `AccessScope` com `departmentIds` (admin: todos os ativos; gestor: `ManagerScope`; funcionário: só o próprio `Employee`). Repositórios de `Employee` recebem o escopo. 404 fora do escopo.
- Módulo `workforce` nasce aqui (`Employee`, histórico de setor, vínculos). `company` ganha CRUD e arquivamento de `Establishment`/`Department` (hoje só nome + padrão). `ManagerScope(membership, department)` N:N.
- Gestor e funcionário: mesmo `Membership` por papel; avaliar como um usuário com `MANAGER` acessa também o próprio `Employee` (RF-31), sem dois papéis no mesmo `Membership`.
- Convite com papel `MANAGER` (com setores) e `EMPLOYEE` (com o `employeeId`), reaproveitando o fluxo de convite da Fundação.
- Desligamento e transferência com data futura: estado derivado da data (sem job que mude status), ou job diário idempotente; avaliar. Encerrar sessões do funcionário desligado na data (RF-16) provavelmente precisa de job diário.
- Contagem de ativos derivada por consulta; bloqueio de cadastro/readmissão no limite com checagem concorrente segura (dois cadastros ao mesmo tempo no último lugar).
- Aviso de jornada contratual usa `LaborPolicyProvider.forDate(data)` (sem `LaborAgreement` ainda, que vem no PRD de configuração); resposta com aviso sem impedir (formato de warning na resposta, não erro).
- UF/município da unidade servem aos feriados locais do PRD de configuração.
- CPF: validação de dígito no domínio, máscara na resposta de listas, nunca no log. RLS nas novas tabelas.
