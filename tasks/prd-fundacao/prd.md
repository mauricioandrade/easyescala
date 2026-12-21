# PRD: Fundação (empresas, acesso e período de teste)

| Campo | Valor |
|---|---|
| Slug | `fundacao` |
| Status | Aprovado |
| Data | 2026-12-21 |
| Responsável | Mauricio |

## 1. Visão geral

A Fundação é a primeira entrega do EasyEscala. Ela permite que o dono da plataforma cadastre uma empresa cliente e o primeiro administrador dela, que esse administrador entre no sistema por convite e convide outros administradores, e que cada empresa fique isolada das demais. Também controla o período de teste de 30 dias. Tudo o que vem depois (cadastros, escala, atestados) depende desta base, e o Posto Itobi precisa dela para começar o piloto.

## 2. Problema

Hoje não existe sistema: não há como uma empresa ter acesso ao EasyEscala. Antes de qualquer funcionalidade de escala, é preciso resolver três coisas:
- **Entrada controlada:** no MVP, quem cria a empresa é o dono da plataforma, e o cliente ganha acesso por convite. Sem cadastro aberto.
- **Isolamento:** o sistema atende várias empresas no mesmo ambiente e guarda dados pessoais (e, mais tarde, dados de saúde). Um vazamento entre empresas inviabiliza o produto e gera risco pela LGPD.
- **Controle comercial:** a cobrança é por assinatura, feita fora do sistema. O dono da plataforma precisa saber o status de cada empresa e o sistema precisa encerrar o teste grátis sozinho, sem nunca apagar dados.

## 3. Metas e métricas de sucesso

| Meta | Métrica | Valor atual | Alvo |
|---|---|---|---|
| Onboarding rápido do piloto | Tempo entre o platform admin começar a cadastrar o Posto Itobi e o admin do posto estar logado | Não existe (sem sistema) | Menos de 10 minutos no total |
| Nenhum vazamento entre empresas | Endpoints com dados de empresa cobertos por teste de isolamento que passa | 0 | 100% (critério de pronto) |
| Convite que funciona sem suporte | Convites aceitos sem reenvio nem suporte | Não existe | Ao menos 90% (acompanhado no piloto) |

## 4. Usuários

| Persona | Descrição | O que precisa |
|---|---|---|
| Platform admin | O dono do EasyEscala (Mauricio) | Cadastrar empresas e o primeiro admin de cada uma, controlar plano, limite e status da assinatura, ver o estado de cada empresa |
| Admin da empresa (`COMPANY_ADMIN`) | Quem administra a empresa cliente (ex.: dono ou gerente do posto) | Entrar com segurança, convidar outros admins, ver o status do teste |
| Pessoa convidada | Quem recebeu o convite por e-mail | Criar a senha e entrar sem ajuda |

## 5. Histórias de usuário

- **US-01**: Como platform admin, quero cadastrar uma empresa com o seu primeiro admin, para dar acesso a um cliente novo.
- **US-02**: Como pessoa convidada, quero abrir o link do convite, conferir que é para mim, criar a senha e aceitar os termos, para entrar no sistema.
- **US-03**: Como usuário, quero entrar com e-mail e senha e sair quando quiser, para usar o sistema com segurança.
- **US-04**: Como usuário, quero redefinir a minha senha por e-mail quando a esquecer, para não depender de suporte.
- **US-05**: Como admin da empresa, quero convidar, reenviar, cancelar convites e desativar outros admins, para dividir a administração.
- **US-06**: Como platform admin, quero ver a lista de empresas com status e fim do teste, e alterar plano, limite e status com histórico, para controlar a cobrança feita por fora.
- **US-07**: Como admin da empresa, quero ser avisado antes de o teste acabar, para converter sem perder o acesso.
- **US-08**: Como usuário que pertence a mais de uma empresa, quero escolher em qual empresa estou trabalhando, para ver só os dados dela.
- **US-09**: Como cliente, quero ter certeza de que nenhuma outra empresa vê os meus dados.

## 6. Fluxos principais

### Fluxo 1: cadastrar empresa e primeiro admin
1. O platform admin informa os dados da empresa (CNPJ, razão social, nome fantasia, UF, município), o plano, o limite de funcionários ativos e a duração do teste (padrão de 30 dias), além do nome e do e-mail do primeiro admin.
2. O sistema cria a empresa em `TRIAL`, com 1 unidade e 1 setor padrão, e envia o convite ao admin.
3. A empresa aparece na lista com status `TRIAL`, a data de fim do teste e o convite `PENDING`.

**Caminhos alternativos e erros:** CNPJ inválido (dígito verificador) ou já cadastrado: o cadastro é recusado com mensagem clara. E-mail inválido: recusado. Se o e-mail já tiver conta em outra empresa, o convite não pede senha nova (Fluxo 2, caso de borda).

### Fluxo 2: aceitar convite
1. A pessoa abre o link do e-mail.
2. A tela mostra o nome da empresa e o nome da pessoa.
3. A pessoa cria a senha (seguindo a política) e aceita os termos de uso e a política de privacidade.
4. O convite vira `ACCEPTED`, a pessoa ganha acesso à empresa com o papel do convite e já entra logada.

**Caminhos alternativos e erros:**
- Link expirado (mais de 72 h): mensagem "convite expirado, peça um novo ao administrador"; o admin vê `EXPIRED`.
- Link já usado, cancelado ou substituído por reenvio: mensagem de convite inválido, sem revelar dados.
- E-mail que já tem conta: a pessoa faz login normal e aceita, sem criar senha nova.

### Fluxo 3: login, troca de empresa e logout
1. O usuário informa e-mail e senha.
2. Se pertence a uma empresa, entra nela. Se pertence a mais de uma, escolhe a empresa (e pode trocar depois).
3. O usuário sai pelo logout ou a sessão expira após 8 h sem uso.

**Caminhos alternativos e erros:** credenciais erradas mostram uma mensagem genérica, sem dizer se o e-mail existe. Após 5 tentativas erradas seguidas, a conta fica bloqueada por 15 minutos. Usuário desativado não entra.

### Fluxo 4: esqueci a senha
1. O usuário informa o e-mail.
2. O sistema responde sempre "se o e-mail existir, enviaremos um link".
3. O link vale 1 h e uma única vez. O usuário define a senha nova, e as outras sessões dele são encerradas.

### Fluxo 5: ciclo do período de teste
1. A empresa nasce em `TRIAL`.
2. Faltando 7 dias e 1 dia, os admins da empresa recebem aviso no app e por e-mail.
3. No vencimento sem conversão, a empresa passa a `SUSPENDED`: somente leitura.
4. O platform admin pode mudar o status manualmente a qualquer momento (ex.: `ACTIVE` ao receber o pagamento, `PAST_DUE` com boleto atrasado). Toda mudança fica no histórico.

## 7. Requisitos funcionais

| ID | Requisito | Entradas | Saídas / ações | História | Prioridade |
|---|---|---|---|---|---|
| RF-01 | O platform admin deve cadastrar uma empresa com o seu primeiro admin | CNPJ, razão social, nome fantasia, UF, município, plano, limite de funcionários ativos, dias de teste, nome e e-mail do admin | Empresa em `TRIAL` + convite enviado | US-01 | Must |
| RF-02 | Ao criar a empresa, o sistema deve criar 1 unidade e 1 setor padrão | Empresa criada | Unidade e setor padrão vinculados | US-01 | Should |
| RF-03 | O sistema deve enviar convite por e-mail com link de uso único válido por 72 h | Convite criado | E-mail com link; convite `PENDING` | US-01, US-05 | Must |
| RF-04 | A tela do convite deve mostrar a empresa e o nome do convidado antes do aceite | Link do convite | Nome da empresa e do convidado | US-02 | Must |
| RF-05 | O aceite deve exigir senha válida e o aceite dos termos e da política de privacidade, guardando as versões aceitas | Senha, aceite | Convite `ACCEPTED`, acesso criado, usuário logado | US-02 | Must |
| RF-06 | Convite para e-mail que já tem conta deve só adicionar o acesso à nova empresa, sem pedir senha nova | Login + aceite | Novo acesso à empresa | US-02, US-08 | Must |
| RF-07 | O admin da empresa deve listar, convidar, reenviar e cancelar convites de outros admins | Nome, e-mail | Convite criado, reenviado (o anterior deixa de valer) ou `REVOKED` | US-05 | Must |
| RF-08 | O admin da empresa deve desativar e reativar outros admins; desativar cancela os convites pendentes e encerra as sessões da pessoa | Admin alvo | Acesso desativado | US-05 | Must |
| RF-09 | O sistema não deve permitir desativar o último admin ativo de uma empresa | Admin alvo | Recusa com mensagem | US-05 | Must |
| RF-10 | O usuário deve entrar com e-mail e senha e sair por logout | E-mail, senha | Sessão aberta ou encerrada | US-03 | Must |
| RF-11 | A senha deve ter no mínimo 10 caracteres e não pode estar na lista de senhas mais comuns | Senha | Aceite ou recusa com o motivo | US-02, US-04 | Must |
| RF-12 | Após 5 tentativas de login erradas seguidas, a conta deve ficar bloqueada por 15 minutos | Tentativas | Bloqueio temporário | US-03 | Must |
| RF-13 | A sessão deve expirar após 8 h sem uso | Inatividade | Usuário volta ao login | US-03 | Must |
| RF-14 | "Esqueci a senha" deve responder sempre a mesma mensagem e enviar link de uso único válido por 1 h | E-mail | Mensagem neutra; e-mail se a conta existir | US-04 | Must |
| RF-15 | Trocar ou redefinir a senha deve encerrar as outras sessões do usuário | Nova senha | Outras sessões encerradas | US-04 | Must |
| RF-16 | Usuário com acesso a mais de uma empresa deve escolher e poder trocar a empresa ativa | Empresa escolhida | Dados exibidos só da empresa ativa | US-08 | Should |
| RF-17 | Cada usuário só deve ver e alterar dados das empresas em que tem acesso, conforme o seu papel | Qualquer requisição | Dados de outra empresa nunca aparecem; recurso de outra empresa é tratado como inexistente | US-09 | Must |
| RF-18 | O platform admin deve listar as empresas com status, plano, limite, fim do teste, número de funcionários ativos e status do convite do primeiro admin | Filtro por status e busca por nome/CNPJ | Lista paginada | US-06 | Must |
| RF-19 | O platform admin deve alterar plano, limite, fim do teste e status da assinatura, com observação | Novos valores | Assinatura atualizada + registro no histórico (autor, data, de/para) | US-06 | Must |
| RF-20 | O platform admin deve reenviar o convite do primeiro admin de uma empresa | Empresa | Novo convite | US-01 | Should |
| RF-21 | Os admins da empresa devem receber aviso no app e por e-mail 7 dias e 1 dia antes do fim do teste | Data de fim do teste | Avisos enviados uma única vez cada | US-07 | Must |
| RF-22 | Ao vencer o teste sem mudança de status, a empresa deve passar a `SUSPENDED` automaticamente | Data de fim do teste | Status `SUSPENDED` + registro no histórico | US-07 | Must |
| RF-23 | Empresa `SUSPENDED` deve ficar somente leitura: login e consulta funcionam, qualquer alteração é recusada com mensagem clara | Requisição de alteração | Recusa com "assinatura suspensa, fale com o suporte" | US-06 | Must |
| RF-24 | O admin da empresa deve ver o status da assinatura e os dias restantes do teste | — | Faixa ou aviso no app | US-07 | Should |
| RF-25 | A conta do platform admin deve existir desde a instalação, sem tela pública de cadastro | — | Platform admin consegue entrar | US-01 | Must |

### Critérios de aceitação

- **RF-01**
  - Dado um CNPJ válido e ainda não cadastrado, quando o platform admin salva, então a empresa aparece na lista em `TRIAL` com fim do teste = hoje + dias de teste, e o convite fica `PENDING`.
  - Dado um CNPJ com dígito verificador inválido ou já cadastrado, quando salva, então o cadastro é recusado com a mensagem do motivo e nada é criado.
- **RF-02**
  - Dado uma empresa recém-criada, quando consultada, então ela tem exatamente 1 unidade e 1 setor padrão.
- **RF-03**
  - Dado um convite criado há mais de 72 h, quando o link é aberto, então aparece "convite expirado" e o convite fica `EXPIRED`.
  - Dado um convite já aceito, quando o mesmo link é aberto de novo, então ele é recusado.
- **RF-04**
  - Dado um link válido, quando aberto, então a tela mostra o nome da empresa e o nome do convidado, e nenhum outro dado.
- **RF-05**
  - Dado um link válido, quando a pessoa cria uma senha válida e aceita os termos, então ela entra logada, o convite fica `ACCEPTED` e as versões dos termos e da política aceitas ficam registradas.
  - Dado que a pessoa não aceitou os termos, quando tenta concluir, então o aceite é recusado.
- **RF-06**
  - Dado um e-mail com conta na empresa A convidado pela empresa B, quando a pessoa faz login e aceita, então ela passa a ter acesso a A e B com a mesma senha.
- **RF-07**
  - Dado um convite pendente, quando o admin reenvia, então o link antigo deixa de funcionar e um novo e-mail é enviado.
  - Dado um convite pendente, quando o admin cancela, então ele fica `REVOKED` e o link deixa de funcionar.
- **RF-08**
  - Dado um admin ativo com sessão aberta, quando outro admin o desativa, então a próxima ação dele leva ao login e ele não consegue mais entrar nessa empresa.
- **RF-09**
  - Dado uma empresa com um único admin ativo, quando alguém tenta desativá-lo, então a ação é recusada com mensagem.
- **RF-10**
  - Dado credenciais corretas, quando o usuário entra, então ele vê a tela inicial do seu papel. Dado o logout, quando ele tenta voltar, então precisa entrar de novo.
- **RF-11**
  - Dado uma senha de 9 caracteres ou presente na lista de senhas comuns, quando enviada, então é recusada com o motivo.
- **RF-12**
  - Dado 5 tentativas erradas seguidas, quando a 6ª é feita, mesmo com a senha certa, então o login é recusado até passarem 15 minutos. A mensagem não revela se o e-mail existe.
- **RF-13**
  - Dado uma sessão sem uso por 8 h, quando o usuário faz uma ação, então é levado ao login.
- **RF-14**
  - Dado um e-mail inexistente e um existente, quando cada um pede redefinição, então a resposta na tela é idêntica, e só o existente recebe e-mail.
  - Dado um link de redefinição com mais de 1 h ou já usado, quando aberto, então é recusado.
- **RF-15**
  - Dado um usuário logado em dois navegadores, quando ele redefine a senha em um, então o outro volta ao login.
- **RF-16**
  - Dado um usuário com acesso a A e B, quando ele troca para B, então só vê dados de B.
- **RF-17**
  - Dado um admin da empresa A, quando ele tenta ler ou alterar qualquer recurso da empresa B (mesmo sabendo o identificador), então recebe a mesma resposta de "não encontrado" de um recurso inexistente.
  - Dado um admin da empresa, quando tenta usar funções do platform admin, então é recusado.
- **RF-18**
  - Dado 3 empresas com status diferentes, quando o platform admin filtra por `TRIAL`, então só as em teste aparecem, com fim do teste e contagem de funcionários ativos (0 nesta entrega).
- **RF-19**
  - Dado uma empresa em `TRIAL`, quando o platform admin muda para `ACTIVE` com observação, então o status muda e o histórico mostra autor, data, de `TRIAL` para `ACTIVE` e a observação.
- **RF-21**
  - Dado um teste que termina em 7 dias, quando chega o dia do aviso, então cada admin ativo recebe um aviso no app e um e-mail, uma única vez, mesmo que a verificação rode mais de uma vez.
- **RF-22**
  - Dado um teste vencido e status ainda `TRIAL`, quando passa o horário da verificação diária, então a empresa fica `SUSPENDED` e o histórico registra a mudança feita pelo sistema.
- **RF-23**
  - Dado uma empresa `SUSPENDED`, quando o admin tenta convidar alguém, então recebe "assinatura suspensa, fale com o suporte", mas continua conseguindo entrar e consultar.
- **RF-24**
  - Dado uma empresa em `TRIAL` com 5 dias restantes, quando o admin entra, então vê "teste grátis: 5 dias restantes".
- **RF-25**
  - Dado uma instalação nova, quando o platform admin entra com as credenciais configuradas na instalação, então ele acessa a área da plataforma. Não existe tela pública para criar platform admin.

## 8. Requisitos não funcionais

- **Isolamento (crítico):** todo dado de empresa é filtrado pela empresa ativa do usuário, com uma segunda barreira no banco. Toda funcionalidade com dados de empresa tem teste automatizado provando o isolamento (meta da seção 3).
- **Segurança de credenciais:** senhas guardadas só com hash forte; tokens de convite e de redefinição guardados só como hash, de uso único; sessão em cookie protegido contra acesso por script e contra CSRF; nada de credencial no armazenamento local do navegador.
- **Rate limit** nas telas públicas (login, convite, esqueci a senha).
- **Privacidade (LGPD):** registrar a versão dos termos e da política aceita por cada usuário, com data. Logs sem senha, token nem CPF completo. Mensagens que não revelam se um e-mail tem conta.
- **Auditoria:** histórico da assinatura (autor, data, de/para, observação); registro de convites (criado, reenviado, cancelado, aceito) e de desativação de admins.
- **Confiabilidade do e-mail:** falha no envio de e-mail não desfaz o cadastro nem o convite; o envio é tentado de novo e o admin pode reenviar.
- **Datas:** fim do teste, avisos e suspensão calculados no fuso `America/Sao_Paulo`.
- **Cobrança nunca apaga dados:** suspensão é só leitura; nenhum dado é removido por mudança de status.

## 9. UI/UX e acessibilidade

- **Diretrizes:** app web React instalável (PWA), em português. Telas desta entrega: login; escolha de empresa; aceitar convite; esqueci a senha / nova senha; área da plataforma (lista de empresas, cadastro, detalhe com assinatura e histórico); área do admin (lista de admins e convites, faixa de status do teste). Não há tela existente para seguir: esta entrega define o visual base (design system ainda a definir).
- **Estados:** toda lista e tela tem carregando, vazio, erro e sucesso. Ex.: lista de empresas vazia com chamada "cadastrar a primeira empresa".
- **Mensagens:** português simples, dizendo o que fazer ("convite expirado, peça um novo ao administrador").
- **Acessibilidade:** navegação completa por teclado, contraste WCAG AA, rótulos em todos os campos, erros de formulário anunciados a leitores de tela e ligados ao campo. Telas de login, convite e senha funcionam bem no celular.

## 10. Fora do escopo

- Convites e papéis de gestor (`MANAGER`) e funcionário (`EMPLOYEE`): dependem de setores e funcionários, que vêm no PRD de cadastros. O mecanismo de convite desta entrega precisa servir para eles depois.
- Bloqueio de novos cadastros pelo limite de funcionários ativos: ainda não há funcionários; entra no PRD de cadastros.
- Cadastro de unidades e setores além do padrão, feriados, convenção coletiva e configurações de escala.
- Cobrança automática (cartão, boleto, Pix), nota fiscal, autoatendimento de troca de plano e cadastro da empresa pelo próprio cliente.
- Login por CPF, autenticação em dois fatores, login social.
- Política de exclusão de dados após cancelamento (vai nos termos de uso; ver questões em aberto).

## 11. Dependências e premissas

| Tipo | Descrição | Responsável |
|---|---|---|
| Dependência | Texto dos termos de uso e da política de privacidade (com versão) para o aceite | Mauricio |
| Dependência | Serviço de envio de e-mail em produção (em desenvolvimento, e-mail fake) | Mauricio |
| Dependência | Lista de senhas mais comuns para a política de senha | Techspec |
| Premissa | No MVP, toda empresa é criada pelo platform admin; não há cadastro aberto | — |
| Premissa | Todo usuário com acesso tem e-mail | — |
| Premissa | Planos são só um nome + limite de funcionários; valores e cobrança ficam fora do sistema | — |

## 12. Riscos

| Risco | Impacto | Mitigação |
|---|---|---|
| Vazamento de dados entre empresas | Alto | Filtro por empresa em todo acesso + barreira no banco + teste de isolamento obrigatório por funcionalidade |
| E-mail de convite cai no spam ou não chega | Médio | Reenvio pelo admin e pelo platform admin; remetente com domínio configurado (SPF/DKIM) em produção; meta de 90% acompanhada no piloto |
| Suspensão automática indevida (erro de data ou fuso) | Alto | Testes nas viradas de dia com fuso fixo; o platform admin reverte manualmente; suspensão nunca apaga dados |
| Termos de uso não prontos atrasam o piloto | Médio | Versão inicial simples para o piloto, substituída depois (o sistema guarda a versão aceita) |

## 13. Questões em aberto

- [ ] Texto e versão inicial dos termos de uso e da política de privacidade, incluindo a política de exclusão de dados após cancelamento (Mauricio, com apoio jurídico).
- [ ] Quais planos existem no início (nomes e limites de funcionários)? Ou o limite é livre por empresa? (Mauricio)
- [ ] Quais dados da empresa são obrigatórios além de CNPJ e razão social (nome fantasia, UF, município)? (Mauricio)
- [ ] O platform admin pode entrar "como" uma empresa para dar suporte? Se sim, com quais registros de auditoria? (Mauricio; fora desta entrega se a resposta for sim)
- [ ] Remetente e domínio de e-mail de produção (Mauricio)

## 14. Notas para a techspec

- Visão §3, §6.5, §6.7, §8.3–8.5: `Membership(user, company, role)`, `AccessScope` resolvido por requisição, 404 em vez de 403, Problem Details, RLS como segunda barreira.
- Sessão: cookie httpOnly + SameSite + CSRF, token de acesso curto e refresh rotativo, ambos em cookie (visão §8.4/8.5). Avaliar sessão de servidor x refresh rotativo para atender "encerrar outras sessões" (RF-08, RF-15) e "expira após 8 h sem uso" (RF-13).
- Tokens: 32 bytes `SecureRandom`, só o SHA-256 no banco; reenvio invalida o anterior.
- Hash de senha: BCrypt ou Argon2.
- Platform admin inicial: criado na subida a partir de variáveis de ambiente, ou por comando de bootstrap (RF-25).
- Verificação diária do teste (avisos e suspensão) idempotente: um aviso por marco, mesmo se o job rodar duas vezes; `Clock` injetado para testar.
- E-mail assíncrono depois do commit (porta `NotificationSender`, Mailpit em dev).
- RF-23 (somente leitura) deve ser uma barreira central, não checada endpoint a endpoint.
- RF-02 cria unidade e setor padrão: os módulos `company`/`workforce` ganham só o mínimo agora.
- Teste de modularidade (Spring Modulith) e de isolamento desde a primeira tarefa.
- Esqueleto do repositório (backend, frontend PWA, docker-compose, e2e) nasce nesta entrega.
