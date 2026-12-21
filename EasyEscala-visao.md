# EasyEscala: documento de visão (pré-spec)

> Objetivo deste documento: amadurecer a ideia antes da spec. Ele junta o que o sistema faz, o contexto legal (dez/2026), o modelo de domínio, as decisões de arquitetura recomendadas e as perguntas que ainda precisam de resposta. Depois ele serve de entrada para o Claude Code escrever a spec.
>
> Data da pesquisa: 21/12/2026. As fontes legais lidas são, na maioria, blogs de escritórios e de fornecedores de ponto. Antes de codar as regras, confira o texto oficial no DOU/Planalto.

---

## 1. O problema e a proposta

**Público-alvo: qualquer empresa que trabalhe com escala**, de qualquer setor e tamanho (decidido em 21/12/2026). O posto de combustível é só um exemplo, não um nicho. Por isso nada no modelo pode supor um setor específico: regras setoriais (como o domingo no comércio) vêm de configuração.

Muitas empresas (posto de combustível, farmácia, clínica, hospital, portaria, mercado, indústria) montam escala em planilha ou papel. Quando a lei muda, a planilha não avisa nada. E a lei mudou agora:

- **EC 141/2026** (promulgada em out/2026): acaba com a 6x1, garante **2 repousos semanais** e reduz a jornada sem reduzir salário. São **42 h/semana de 16/12/2026 a 15/12/2027** e **40 h a partir de 16/12/2027**.
- **Portaria MTE 2.041/2026** (DOU nov/2026, retificada em 25/11/2026) regulamenta a emenda. Traz média semanal calculada no mês, regras de domingo, divisores 210 e 200, corte do banco de horas e regras para a 12x36.

**Proposta do EasyEscala:** web simples e agradável em que o admin da empresa monta a escala mensal em minutos. O sistema **valida a escala contra a lei vigente na data** e avisa o que estiver fora (sem impedir; seção 5, "Severidade das regras"), o funcionário vê a escala dele e envia justificativas (atestado).

**Diferencial realista:** motor de regras que acompanha a vigência da lei (44 h → 42 h → 40 h) e explica cada violação em português claro. O concorrente de referência (escala.app / Escala Jornadas) vende exatamente isso: escala-base replicável, regras CLT e sindicais com alerta ou bloqueio, trocas de turno, ausências e notificações.

---

## 2. Escopo: só escala (decidido em 21/12/2026)

O EasyEscala, nesta etapa, é **gestão de escala**: planejar, validar contra a lei, publicar e tratar ausências. **Registro de ponto está fora do escopo.**

Por que isso importa: registrar ponto com valor legal cai na **Portaria MTP 671/2021** (software registrado no INPI, atestado técnico, comprovante a cada marcação, arquivos AFD assinado e AEJ, guarda de 5 anos). Escala não tem nada disso: só precisa respeitar as regras de jornada (CLT, EC 141, Portaria 2.041).

Consequências práticas para a spec:
- **Não modelar** marcação, espelho de ponto, banco de horas nem fechamento de período.
- As horas que o sistema calcula são **horas planejadas** (previstas pela escala), não horas trabalhadas.
- Se o ponto voltar um dia, ele vira um módulo novo que lê a escala publicada. Nada do que está aqui precisa ser desfeito.

---

## 3. Atores e permissões (multi-tenant)

| Papel | Escopo | Pode |
|---|---|---|
| `PLATFORM_ADMIN` (você) | Toda a plataforma | Cadastrar empresas (tenants), criar o primeiro admin de cada uma, gerenciar plano, limite e status da assinatura, ver métricas e a contagem de funcionários ativos por empresa |
| `COMPANY_ADMIN` | Uma empresa inteira | Cadastrar unidades, setores, funcionários, turnos e gestores; montar e publicar escalas de qualquer setor; aprovar ou recusar justificativas; configurar feriados locais e regras da convenção coletiva |
| `MANAGER` (gestor, **MVP**) | Só os setores atribuídos a ele | Cadastrar e editar funcionários dos seus setores, montar, publicar e alterar a escala deles, aprovar ou recusar atestados dos seus funcionários, convidar funcionários dos seus setores. **Não** mexe em convenção, feriados, unidades, setores nem em outros gestores |
| `EMPLOYEE` | A si mesmo | Ver a escala, enviar atestado ou justificativa, pedir troca de turno (fase 2) |

Um mesmo usuário (CPF ou e-mail) pode, no futuro, pertencer a mais de uma empresa. Por isso o vínculo fica em `Membership(user, company, role)`, não no usuário. O gestor tem, além disso, `ManagerScope(membership, department)`: um gestor pode ter vários setores, e um setor pode ter mais de um gestor (ex.: coordenadora diurna e noturna).

### Gestor e escopo de acesso (decidido em 21/12/2026)

- **Por que no MVP:** o público é qualquer empresa, e empresas médias (rede de lojas, hospital, indústria) já precisam de alguém que monte a escala só da sua parte. Limitar o acesso afeta quase toda consulta; colocar isso depois de tudo pronto dá muito retrabalho e abre risco de vazar dados entre setores.
- **Como o acesso é limitado:** cada requisição resolve um `AccessScope` a partir do token:
  - `COMPANY_ADMIN` → todos os setores da empresa;
  - `MANAGER` → só os setores do `ManagerScope`;
  - `EMPLOYEE` → só ele mesmo.
  
  Todo repositório de `Employee`, `MonthlySchedule`, `Absence` e similares recebe o escopo e filtra por `department_id IN (...)`. **Nunca** confiar no `departmentId` vindo da URL ou do corpo sem checar contra o escopo.
- **Acesso negado devolve 404, não 403**, para não revelar que o recurso existe em outro setor.
- **Testes obrigatórios de isolamento:** gestor do setor A tentando ler, editar, publicar e aprovar coisas do setor B, para cada endpoint. São os testes mais importantes do sistema, junto com os do motor de regras.
- **Funcionário em mais de um setor:** no MVP, cada funcionário pertence a **um** setor por vez (com histórico de transferência). Quem cobre outro setor eventualmente fica para a fase 2 (empréstimo de funcionário).
- **Fora do MVP:** aprovação em dois níveis (o gestor monta e o admin aprova antes de publicar) e gestores com permissões diferentes entre si.

---

## 4. Ajustes no modelo que você descreveu

Exemplo dado: *Posto Itobi: CNPJ, razão social, quantidade de funcionários, método de escala definido.*

1. **"Quantidade de funcionários" não deve ser um campo.** É derivada da contagem de funcionários ativos. Se for digitada, fica desatualizada. O limite do plano de cobrança fica em `Subscription.maxActiveEmployees` (seção 6.7).
2. **O método de escala não pertence à empresa.** Num posto, os frentistas costumam fazer 12x36 e o administrativo 5x2. A empresa pode ter uma escala *padrão*, mas a escala é atribuída por **funcionário** ou por **equipe**, com data de vigência (o funcionário pode mudar de 12x36 para 5x2 em março).
3. **Faltam dados que mudam regras:**
   - **Setor/CNAE**: no comércio, o repouso cai no domingo ao menos 1 vez a cada 3 semanas; nas demais atividades, preferencialmente 1 vez a cada 4 semanas.
   - **UF e município**: feriados estaduais e municipais.
   - **Convenção coletiva**: limite semanal menor, intervalo reduzido de 30 min, 12x36 em atividade insalubre (exige acordo coletivo ou autorização fiscal, segundo a 2.041).
   - **Funcionário**: CPF, data de admissão, cargo, jornada contratual, se é insalubre e se é "hipersuficiente" (dispensado do controle de jornada, mas não dos 2 repousos).
4. **Unidade e setor**: uma empresa (CNPJ raiz) pode ter filiais (`Establishment`: lojas, postos, hospitais), e cada unidade tem setores (`Department`: UTI, caixa, pista, produção). **A escala é montada por setor.** Empresa pequena tem 1 unidade com 1 setor, criados automaticamente no cadastro, e nem percebe a divisão.

---

## 5. Regras de negócio que o motor precisa conhecer

Cada regra precisa de **vigência** (`validFrom`/`validTo`), porque o mesmo mês pode cruzar uma mudança de lei (dez/2026 cruza 44 h → 42 h no dia 16).

| Regra | Fonte | Observação para o sistema |
|---|---|---|
| Limite semanal: 44 h → **42 h (16/12/2026)** → **40 h (16/12/2027)** | EC 141, Portaria 2.041 | Parâmetro com data de vigência, nunca constante no código |
| **Média semanal calculada no mês** (soma das horas do mês ÷ semanas do mês, comparada ao limite) | Portaria 2.041, art. 8º (segundo Pontotel) | A fórmula exata e se o mês é calendário ainda precisam ser conferidas no texto oficial |
| **2 repousos semanais remunerados** de 24 h | EC 141 | Retificação de 25/11 mexeu no art. 4º, §3º (ao menos um repouso dentro de 6 dias consecutivos de trabalho). Conferir o texto |
| Domingo: comércio 1 a cada 3 semanas; demais, preferencialmente 1 a cada 4. Escala de revezamento mensal | Portaria 2.041 (art. 5º ou 11, as fontes divergem) | Alerta (não bloqueio) para "preferencialmente" |
| Trabalho no repouso: pagamento em dobro ou folga compensatória na mesma semana | Portaria 2.041 | O sistema sugere a folga compensatória |
| Interjornada mínima de 11 h | CLT art. 66 | Aviso grave (ver "Severidade das regras") |
| No máximo 6 dias seguidos de trabalho (repouso ao menos 1 vez a cada 7 dias) | Lei 605/49, OJ 410 SDI-1 do TST, Portaria 2.041 art. 4º §3º (retificado) | Aviso grave. Pega folgas "fixas" mal posicionadas na virada de semana |
| Feriado trabalhado: **1 folga compensatória para cada feriado** ou pagamento em dobro | Lei 605/49 art. 9º, Súmula 146 do TST | Não existe regra de "1 folga a cada 2 feriados". O sistema controla um saldo de feriados por funcionário (seção 11.4) |
| Intervalo intrajornada: acima de 6 h, de 1 h a 2 h (30 min por norma coletiva); de 4 h a 6 h, 15 min | CLT art. 71 | Configurável pela convenção |
| Hora extra: no máximo 2 h por dia, adicional mínimo de 50% | CLT art. 59 | Na 12x36, hora extra só acima das 12 h |
| Hora noturna das 22 h às 5 h, adicional mínimo de 20%, hora reduzida de 52min30s | CLT art. 73 | Afeta o cálculo de horas, não só o valor |
| **12x36**: 12 h de trabalho e 36 h de descanso; 15 plantões (180 h) em mês de 30 dias, 16 (192 h) em mês de 31 | CLT art. 59-A | Com 42 h, um mês de 31 dias excede cerca de 6 h; com 40 h, quase todo mês excede. **O sistema precisa mostrar esse excedente** |
| Feriado na 12x36 | CLT art. 59-A (feriado já compensado) × Súmula 444 do TST (em dobro) | Tornar configurável por convenção |
| Divisor do salário-hora: 220 → **210** → **200** | Portaria 2.041 | **Fora do MVP**: só importa para calcular valores, e o sistema trabalha só com horas |
| Fiscalização com dupla visita: multas da fase de 42 h a partir de 16/03/2027 | Portaria 2.041, art. 17 | Bom argumento comercial: a empresa ainda tem margem para se adequar |

> A **6x1 deixa de ser válida** (não garante 2 repousos). O catálogo de escalas deve oferecê-la apenas como "legado" ou nem oferecer.

### Catálogo inicial de padrões de escala

| Padrão | Ciclo | Observação |
|---|---|---|
| 5x2 | 7 dias | Padrão pós-EC 141; com 42 h, por exemplo, 8h24 × 5 |
| 12x36 | 2 dias | Equipes A/B alternadas; validar o excedente mensal |
| 4x2, 4x3 | 6 e 7 dias | |
| 24x48, 24x72 | 3 e 4 dias | Vigilância e bombeiro civil; validar limites e norma coletiva |
| 12x60, 12x72 | 3 e 4 dias | |
| Personalizada | N dias | Padrão de ciclo livre (T,T,F,F,...), sempre passando pelas validações |

Todo padrão se resume a **um ciclo de N dias + um turno + uma data de início (âncora)**. Isso simplifica o gerador: um único algoritmo genérico de ciclo, mais um Strategy só onde há regra especial.

### Modelo de domínio da escala

```
Company ─┬─ Establishment (unidade: loja, posto, hospital) ─┬─ Holiday (feriados locais, pela UF/município)
         │                                                 └─ Department (setor: UTI, caixa, pista)
         │                                                       ├─ ManagerScope (quais gestores)
         │                                                       └─ Employee ─── ScheduleAssignment (padrão, desde quando)
         ├─ LaborAgreement (parâmetros da convenção, com vigência)
         └─ Membership (usuário + papel)

Shift (turno: 06:00–18:00, intervalo 1h)      SchedulePattern (ciclo: [T,T,F,F,...], N dias)

MonthlySchedule (setor + mês, versão, status DRAFT/PUBLISHED/SUPERSEDED)
   ├─ DayAssignment (funcionário + data + tipo)
   │    tipo: WORK | REST | HOLIDAY_OFF | VACATION | MEDICAL_LEAVE | OTHER_LEAVE
   │    └─ WorkSegment[] (início, fim) ← 1 segmento = turno normal; 2+ = turno partido
   └─ ScheduleRevision (versão, autor, data, motivo obrigatório, dias afetados)

Absence (funcionário, período, tipo, anexo, status PENDING/APPROVED/REJECTED)
Violation (calculada, não persistida: regra, severidade, funcionário, datas, mensagem)
```

Decisões embutidas no modelo:
- **`SchedulePattern` + `anchorDate`** geram qualquer escala cíclica. Para saber o que o funcionário faz no dia D: `pattern[(D - anchor) mod N]`. **Cada posição do ciclo é um código de turno ou folga**, não só "trabalha/folga" (ajuste vindo do piloto). A 12x36 é `[D12, F]`; a 5x2 é `[C, C, C, C, C, F, F]` ancorada numa segunda-feira; o rodízio semanal manhã/tarde do posto é um ciclo de 14 dias ancorado num sábado (seção 11.4).
- **Variante do turno por tipo de dia:** um `Shift` pode ter horário diferente em domingo e feriado (ex.: manhã 05:00–13:00 nos dias úteis e 06:00–13:00 em domingo e feriado). O gerador escolhe a variante pela data.
- **Início da semana da escala configurável por empresa** (`scheduleWeekStart`, padrão segunda-feira). No posto é sábado, dia da troca de turno. Os totais semanais e a regra de 2 repousos usam essa semana.
- **Equipes A/B da 12x36** são apenas a mesma `SchedulePattern` com âncoras deslocadas em 1 dia. Não precisa de uma entidade "equipe" no MVP.
- **`DayAssignment` é a fonte da verdade** depois que o rascunho é gerado. O padrão só serve para gerar e para sugerir. Isso permite que o admin edite livremente.
- **Turno partido é configuração da empresa** (decidido em 21/12/2026). `CompanySettings.allowSplitShift` (padrão `false`). Desligado, o `DayAssignment` aceita só 1 `WorkSegment` e a grade mostra um turno por célula. Ligado, aceita 2 ou mais segmentos, e a célula mostra os blocos (ex.: 07–11 | 15–19). O modelo é sempre o mesmo (lista de segmentos), só a validação muda. Assim não existe migração quando uma empresa liga a opção.
  - O intervalo entre segmentos conta como **intervalo intrajornada** (CLT art. 71): mais de 2 h só com acordo escrito ou norma coletiva. Isso vira o parâmetro `LaborAgreement.maxIntraShiftBreak`, com padrão de 2 h. Acima dele, o sistema dá aviso grave.
  - As horas do dia são a soma dos segmentos. A interjornada de 11 h conta do fim do último segmento até o início do primeiro do dia seguinte.
  - `Shift` (turno modelo) também pode ter vários segmentos, para o admin aplicar "turno partido padrão" com um clique.
- **Turno que atravessa a meia-noite** (22:00–06:00) pertence ao dia em que começa. As horas noturnas são calculadas a partir de `LocalDateTime` início/fim, nunca de `LocalTime` sozinho.
- **Violações não são salvas.** São recalculadas sempre que a escala muda. Ao publicar, guarda-se apenas um snapshot ("publicada com 2 alertas aceitos por Fulano").
- **Publicação é versionada**: alterar uma escala publicada cria a versão N+1 e marca a anterior como `SUPERSEDED`. O histórico é o "quadro de revezamento" que a fiscalização pode pedir.
- **Alterar escala publicada exige motivo** (decidido em 21/12/2026):
  - O motivo é obrigatório e tem tamanho mínimo, para evitar "." ou "ajuste". Opcionalmente, pode vir de uma lista (`COVERAGE`, `EMPLOYEE_REQUEST`, `ABSENCE`, `ERROR_FIX`, `OTHER`) com um texto livre.
  - Sem motivo, a API responde 422.
  - Cada `ScheduleRevision` registra autor, data e hora, motivo e o diff (quais dias de quais funcionários mudaram, de quê para quê).
  - **Os funcionários afetados são notificados** com o antes e o depois do dia alterado. Os não afetados não recebem nada.
  - O rascunho (`DRAFT`) é editado livremente, sem motivo. A regra vale só depois da publicação.
  - A mudança passa pelo motor de regras como qualquer outra. Um alerta aceito na alteração fica registrado na revisão.

### Como o motor de regras roda

```
validate(MonthlySchedule, contexto) → List<Violation>

contexto = escala do mês + últimos 6 dias do mês anterior (para interjornada,
           repouso semanal e rodízio de domingo que cruzam a virada do mês)
           + feriados + LaborPolicy vigente em cada data + LaborAgreement da empresa
```

### Severidade das regras (decidido em 21/12/2026)

**Regra trabalhista nunca impede a publicação: ela avisa.** Motivo: no piloto, alguns arranjos fora da regra (ex.: 9 h de descanso entre sábado à tarde e domingo de manhã) são acordo entre os próprios funcionários, e quem decide é a empresa. O papel do sistema é informar com clareza, não travar.

| Severidade | Quando | Efeito |
|---|---|---|
| ⛔ **Impossível** (`BLOCKING`) | Só o que não pode existir fisicamente ou contradiz dados: mesma pessoa em dois turnos sobrepostos; turno em dia de férias, atestado aprovado ou afastamento; funcionário desligado ou ainda não admitido na data; turno com fim antes do início | Não deixa salvar |
| 🔴 **Aviso grave** (`LEGAL_WARNING`) | Regras da lei: interjornada < 11 h, mais de 6 dias seguidos, menos de 2 repousos na semana, limite semanal ou média do mês estourados, intervalo fora da regra, feriado trabalhado sem folga compensatória | Deixa publicar, mas exige **confirmação explícita** na hora de publicar ou alterar |
| 🟡 **Atenção** (`ADVISORY`) | Boas práticas e "preferencialmente": domingo de folga há muitas semanas, folga de feriado atrasada, cobertura abaixo do mínimo, café com gente demais no mesmo horário | Só mostra |

Como o aviso grave funciona:
- Cada aviso diz **o que a lei pede, o que a escala tem e o risco** em português simples. Ex.: "Lei: 11 h de descanso entre jornadas (CLT art. 66). João: 9 h (sáb 21:00 → dom 06:00). Risco: as 2 h que faltam podem ser cobradas como hora extra." Não é parecer jurídico, e o texto diz isso.
- Ao publicar com avisos graves, aparece a lista e um botão "Publicar mesmo assim". Quem publicou e quais avisos estavam ativos ficam gravados na versão da escala.
- **Avisos recorrentes podem ser marcados como conhecidos:** a empresa registra uma vez o motivo (ex.: "acordo entre os frentistas sobre o domingo"), e aquele tipo de aviso, para aqueles funcionários e aquele padrão, passa a aparecer recolhido, sem pedir confirmação a cada mês. Ele continua visível no painel e no relatório.
- Os parâmetros da convenção coletiva continuam com limite legal (não dá para cadastrar "intervalo de 10 min" como regra da empresa). A empresa pode publicar uma escala fora da regra, mas não pode redefinir a regra.

Cada `ScheduleRule` é independente e testável sozinha. Os testes de cada regra são tabelados, com casos obrigatórios nas datas de transição (15/12/2026 → 16/12/2026, 15/12/2027 → 16/12/2027) e em meses de 28, 30 e 31 dias.

### Parâmetros da convenção coletiva (decidido em 21/12/2026)

**Decisão:** editáveis por empresa já no MVP, mas só uma **lista fechada** de parâmetros, cada um com o padrão da CLT e um limite que o sistema não deixa ultrapassar. Não haverá editor livre de regras.

**Motivo:** com regras fixas, o motor gera alertas que não valem para empresas com convenção (caso típico: feriado na 12x36 em posto de combustível). O admin passa a ignorar os alertas, e o diferencial do produto se perde. Um editor livre seria caro, difícil de testar e permitiria configurar algo ilegal.

| Parâmetro (`LaborAgreement`) | Padrão (CLT) | Limite validado pelo sistema |
|---|---|---|
| `minIntraShiftBreak`: intervalo mínimo em jornada acima de 6 h | 60 min | ≥ 30 min. Abaixo de 60 exige informar a convenção |
| `maxIntraShiftBreak`: pausa máxima entre períodos (turno partido) | 2 h | Acima de 2 h exige `hasWrittenAgreement = true` |
| `holidayHandling12x36`: feriado na 12x36 | `COMPENSATED` (CLT art. 59-A) | ou `EXTRA_WORK` (Súmula 444 do TST) |
| `weeklyHoursLimit`: limite semanal | O da lei vigente (`LaborPolicy`) | Só ≤ ao da lei |
| `unhealthy12x36Allowed`: 12x36 em atividade insalubre | `false` | `true` só com a convenção informada |

Regras:
- **Vigência:** cada conjunto de parâmetros tem `validFrom`/`validTo`, porque a convenção é renovada todo ano. O motor busca o conjunto vigente em cada data, como faz com a `LaborPolicy`.
- **Valor efetivo** = `LaborAgreement` vigente, se existir, senão `LaborPolicy` (lei). Resolvido num único `EffectiveRulesResolver`. As regras nunca leem constantes.
- **Rastreabilidade:** qualquer parâmetro fora do padrão exige `agreementReference` (número ou nome da convenção/acordo, opcionalmente o PDF anexado). Alterações vão para a auditoria.
- **Empresa nova** nasce sem `LaborAgreement` (tudo pelo padrão da CLT). Quem não tem convenção não precisa configurar nada.
- **Parâmetro novo** = coluna nova + migração Flyway + leitura na regra correspondente. A estrutura não muda.
- **API:** `GET/POST /api/v1/labor-agreements` (lista e cria uma vigência nova). Uma vigência já iniciada não é editada; corrige-se criando outra.
- **Validação de limites** no domínio (`LaborAgreement` não pode ser construído com valor abaixo da lei), retornando 422 com o motivo.

---

## 6. Fluxos principais

### 6.1 Montar a escala do mês (o coração do produto)
1. O admin ou o gestor escolhe o setor (entre os que pode ver) e o mês.
2. O sistema **gera um rascunho** a partir do padrão de cada funcionário (ciclo + âncora), já marcando feriados, férias e afastamentos.
3. O admin ajusta numa **grade de calendário** (funcionários nas linhas, dias nas colunas): arrasta folgas e troca turnos.
4. A cada alteração, o motor revalida e mostra os problemas: ⛔ impossível (dois turnos sobrepostos, turno em dia de férias), 🔴 aviso grave (interjornada < 11 h, só 1 repouso na semana) e 🟡 atenção (domingo sem folga há muitas semanas, cobertura baixa). Só o ⛔ impede salvar.
5. O admin **publica** a escala. A versão fica imutável e os funcionários são notificados.
6. Para alterar depois, o admin edita os dias, e o sistema **pede o motivo** antes de salvar. Isso gera uma nova versão, e só os funcionários afetados são notificados. O histórico fica guardado, porque a escala de revezamento precisa estar disponível à fiscalização.
7. Cobertura mínima (MVP, por turno e tipo de dia): "a pista precisa de 2 frentistas por turno; domingo, 2 de manhã e 2 à tarde". O sistema avisa quando um turno fica abaixo do mínimo.

### 6.2 Justificativa e atestado
1. O funcionário envia uma foto ou PDF do atestado com o período.
2. O admin da empresa ou o gestor do setor do funcionário aprova ou recusa. Se aprova, os dias viram `MEDICAL_LEAVE` na escala e na apuração.
3. **LGPD:** atestado é **dado pessoal sensível (saúde)**. Ele precisa de storage criptografado, acesso só para o admin da empresa, o gestor do setor do funcionário e o próprio funcionário, URL assinada e temporária, log de quem acessou e política de retenção. **Não pedir nem exibir CID** por padrão.
4. Afastamento acima de 15 dias tem tratamento próprio (INSS). O sistema só sinaliza.

### 6.3 Troca de turno (fase 2)
1. O funcionário A pede para trocar o dia X com o funcionário B.
2. B aceita. O motor valida a escala resultante dos dois (repousos, interjornada, limite).
3. O admin aprova. Isso gera uma nova versão da escala publicada, com o motivo registrado.

### 6.4 Férias e afastamentos
O admin lança o período (férias, licença, afastamento INSS). Os dias ficam travados na escala, e o gerador já os respeita ao montar o rascunho.

### 6.5 Convite e primeiro acesso (decidido: convite por e-mail)
Vale para os dois casos: o platform admin convidando o admin de uma empresa nova, e o admin da empresa convidando um funcionário.

1. O admin cadastra a pessoa com nome, e-mail e papel, e clica em **Convidar**. Isso cria um `Invitation` com status `PENDING`.
2. O sistema envia um e-mail com um link `https://.../convite/{token}`.
   - O token é aleatório (32 bytes, `SecureRandom`). **No banco fica só o hash** (SHA-256), nunca o token em si.
   - O link vale **72 h** e serve **uma única vez**.
3. A pessoa abre o link e vê o nome da empresa e o próprio nome, para confirmar que o convite é para ela. Ela define a senha (com política mínima de força) e aceita os termos de uso e a política de privacidade, guardando a versão aceita, por causa da LGPD.
4. O token é consumido: o convite passa a `ACCEPTED`, o `User` fica ativo, é criado o `Membership(user, company, role)` e a pessoa já entra logada.
5. Casos de borda:
   - **Expirou:** a tela diz "convite expirado, peça um novo ao administrador". O admin vê o status `EXPIRED` e reenvia.
   - **Reenviar** invalida o token anterior.
   - **O e-mail já tem conta em outra empresa:** o convite só cria um novo `Membership`, sem pedir senha de novo. A pessoa faz login normal e aceita.
   - **O admin desativa o funcionário:** os convites pendentes são cancelados (`REVOKED`).
   - **Funcionário sem e-mail:** no MVP, o e-mail é obrigatório para ter acesso. Mesmo assim, o funcionário pode ser cadastrado **sem acesso** e aparecer na escala normalmente. É o caso do frentista que não usa o app; a escala impressa continua valendo para ele.
6. **"Esqueci a senha"** usa o mesmo mecanismo (token de uso único com hash, validade curta de 1 h). Por segurança, a resposta é sempre "se o e-mail existir, enviaremos um link", para não revelar quais e-mails têm conta.
7. Endpoints: `POST /api/v1/invitations`, `POST /api/v1/invitations/{id}/resend`, `DELETE /api/v1/invitations/{id}`, `GET /api/v1/public/invitations/{token}` (dados para a tela) e `POST /api/v1/public/invitations/{token}/accept`. Os endpoints públicos têm rate limit.

### 6.6 Importação de funcionários por planilha (decidido: MVP)
Motivo: com o público aberto a qualquer empresa, cadastrar 200 funcionários à mão faz o cliente desistir no primeiro dia.

1. **Modelo para baixar:** o admin ou o gestor baixa um modelo `.xlsx` (também aceita `.csv` em UTF-8, separador `;` ou `,`). Colunas: nome, CPF, e-mail (opcional), cargo, data de admissão, unidade, setor, padrão de escala, data de início do padrão, turno, jornada contratual. A aba de instruções lista os valores válidos daquela empresa (unidades, setores, padrões e turnos já cadastrados).
2. **Envio e prévia (sem gravar nada):** o sistema valida linha a linha e mostra uma prévia com três grupos:
   - ✅ **novas**: funcionários que serão criados;
   - 🔄 **atualizações**: CPF já existe na empresa. Mostra o antes e o depois; atualizar é opção marcada pelo usuário;
   - ❌ **erros**: CPF inválido (dígito verificador), CPF repetido na planilha, e-mail inválido ou duplicado, setor ou padrão inexistente, data impossível, campo obrigatório vazio. Cada erro traz o número da linha e o motivo em português.
3. **Confirmação:** grava só as linhas válidas, numa única transação. As linhas com erro podem ser baixadas numa planilha de volta, com a coluna "erro", para corrigir e reenviar.
4. **Convites opcionais:** uma caixa "enviar convite por e-mail para quem tem e-mail" (desmarcada por padrão). Os convites saem de forma assíncrona, depois do commit.
5. **Escopo:** o gestor só importa para os setores dele. Uma linha com setor fora do escopo vira erro, nunca é gravada.
6. **Limites e segurança:**
   - Até 1.000 linhas e 5 MB por arquivo.
   - Leitura com Apache POI em modo streaming, para não carregar a planilha inteira na memória.
   - Recusar macros (`.xlsm`) e fórmulas: o sistema lê só os valores.
   - Ao exportar a planilha de erros, escapar células que começam com `=`, `+`, `-` ou `@`, para evitar injeção de fórmula ao abrir no Excel.
7. **Auditoria:** cada importação vira um `EmployeeImport`, com autor, data, nome do arquivo, totais (criados, atualizados, com erro) e status (`PREVIEWED → CONFIRMED` ou `DISCARDED`). A prévia expira em 1 h.
8. **Endpoints:**
   - `GET /api/v1/employee-imports/template`
   - `POST /api/v1/employee-imports` (multipart, devolve a prévia com um id)
   - `POST /api/v1/employee-imports/{id}/confirm`
   - `GET /api/v1/employee-imports/{id}/errors` (a planilha de erros)

### 6.7 Plano e cobrança (decidido: assinatura por funcionário ativo, cobrança por fora)

**Modelo de negócio:** assinatura mensal com preço por **funcionário ativo**. O preço acompanha o tamanho da empresa.

**O que o MVP faz:**
- Cada empresa tem uma `Subscription`: plano, limite de funcionários ativos (`maxActiveEmployees`), status (`TRIAL`, `ACTIVE`, `PAST_DUE`, `SUSPENDED`, `CANCELLED`), início, fim do teste e observações.
- **Funcionário ativo** = funcionário com status ativo no cadastro (não desligado). Funcionário sem acesso ao app também conta, porque aparece na escala.
- **Limite:**
  - aviso ao admin da empresa ao chegar a 90% do limite;
  - **bloqueio de novos cadastros e importações** acima do limite, com mensagem clara ("seu plano permite N funcionários; fale com o suporte"). Na importação, a prévia já mostra quantas linhas passariam do limite;
  - **nunca** bloquear a escala já existente nem a visualização: o cliente não pode ficar sem escala por causa de cobrança.
- **Teste grátis:** a empresa nasce em `TRIAL` com 30 dias (configurável pelo platform admin). Avisos com 7 dias e 1 dia de antecedência. Ao vencer sem conversão, vira `SUSPENDED`.
- **Suspensa:** só leitura (ver e exportar escalas). Não cria nem altera nada. Os dados ficam guardados; a política de exclusão após cancelamento precisa estar nos termos de uso (LGPD).
- **Platform admin** (você): cria a empresa já com plano e teste, troca plano e limite, muda o status manualmente (ex.: `PAST_DUE` quando o boleto atrasa, `ACTIVE` quando paga) e vê, por empresa, a contagem de funcionários ativos para emitir a cobrança.
- **Histórico:** toda mudança de plano ou status fica registrada (autor, data, de/para), para resolver disputas de cobrança.

**Fora do MVP:** cobrança automática (cartão, boleto, Pix) por um gateway de pagamento, emissão de nota fiscal, autoatendimento de troca de plano e cadastro da empresa pelo próprio cliente (no MVP, quem cria a empresa é você). A cobrança é emitida manualmente fora do sistema.

**Preparação para depois:** a cobrança automática entra como uma porta `BillingGateway` no módulo `billing`, com um adaptador por gateway. O status da assinatura passa a ser alterado por webhook em vez de manualmente, e o resto do sistema não muda.

---

## 7. IA local: onde ajuda de verdade

Separe **otimização** de **linguagem**. São ferramentas diferentes.

| Necessidade | Ferramenta certa | Fase |
|---|---|---|
| "Gere a melhor escala respeitando as regras, a cobertura e as preferências" | **Solver de restrições** (Timefold Solver, sucessor do OptaPlanner, em Java). Determinístico, explicável, sem GPU | 2 |
| Explicar uma violação em linguagem simples ("Maria só tem 1 repouso na semana de 08/12") | Texto montado pelo próprio motor de regras, sem LLM | MVP |
| Comandos em linguagem natural ("dá folga pro João dia 25 e cobre com o Pedro") | LLM local (Ollama + modelo pequeno) com tool calling sobre a API do EasyEscala | 3 |
| Ler o atestado (datas, dias, nome do médico, CRM) para pré-preencher | OCR (Tesseract) + LLM local, **sempre com revisão humana** | 3 |
| Tirar dúvida de legislação | Evitar. Risco de alucinar regra trabalhista. Se fizer, só com RAG sobre o texto oficial e com citação | — |

Fazer local é uma boa escolha justamente pela LGPD do atestado. Deixe a IA atrás de uma porta de saída (`AssistantPort`), para poder trocar de modelo ou desligar sem mexer no domínio.

---

## 8. Arquitetura recomendada

### 8.1 Estilo: monolito modular
Um único deploy Spring Boot 4 / **Java 25**, dividido em módulos com fronteiras claras (Spring Modulith ajuda a verificar isso em teste):

```
easyescala/
├── identity      (usuários, login, papéis, memberships)
├── company       (empresas, unidades, setores, feriados, convenção)
├── workforce     (funcionários, contratos, padrão de escala atribuído)
├── scheduling    (gerador, motor de regras, escala mensal, publicação)  ← domínio rico
├── absence       (justificativas, atestados, férias)
├── billing       (assinatura, plano, limite de funcionários ativos, teste grátis)
└── shared        (tenant, auditoria, erros, utilitários de data)
```

**Hexagonal: só onde paga o custo.** O módulo `scheduling` tem regra de negócio de verdade, mudança legal e testes pesados. Lá vale ter um domínio puro (sem Spring/JPA), portas e adaptadores. `company`, `workforce` e `identity` são basicamente CRUD: controller → service → repository resolve, sem cerimônia. Isso equilibra a sua preferência por Clean Architecture com o "hexagonal só se precisar".

### 8.2 Design patterns com motivo
| Pattern | Onde |
|---|---|
| **Strategy** | `ScheduleGenerator` por padrão especial; `HoursBreakdownCalculator` por regime (separa as horas planejadas em normais, noturnas, além do limite e em feriado/repouso; só horas, nunca R$) |
| **Specification / Chain of Responsibility** | Cada regra trabalhista é uma `ScheduleRule` (`WeeklyLimitRule`, `TwoRestDaysRule`, `InterShiftRestRule`, `SundayRotationRule`...) que devolve uma lista de `Violation(severity, message, refs)`. Regra nova = classe nova |
| **Policy com vigência** | `LaborPolicyProvider.forDate(date)` devolve os parâmetros (limite 44/42/40, repousos) da data. É o que absorve as mudanças da EC 141 |
| **State** | Estados da escala: `DRAFT → PUBLISHED → SUPERSEDED` e da justificativa: `PENDING → APPROVED/REJECTED` |
| **Domain events** | `SchedulePublished` → notificação; `AbsenceApproved` → atualiza a escala |
| **Template Method** | Exportação da escala (PDF, Excel) com o mesmo esqueleto e formatos diferentes |

### 8.3 API REST
- Versão no path: `/api/v1/...`. Recursos aninhados pelo tenant vindo do token, **nunca** do path (evita IDOR).
- Exemplos: `POST /api/v1/companies` (plataforma), `GET /api/v1/employees?page=0&size=20&sort=name`, `POST /api/v1/schedules/{yearMonth}/generate`, `PATCH /api/v1/schedules/{id}/assignments`, `POST /api/v1/schedules/{id}/publish`, `POST /api/v1/absences` (multipart).
- Erros no formato **RFC 9457 Problem Details** (Spring já suporta). Violações de regra retornam 422 com a lista de violações.
- **Concorrência na grade**: `@Version` (lock otimista) e `ETag`/`If-Match`, porque dois admins podem editar a mesma escala.
- OpenAPI gerado com springdoc. Paginação padrão. Datas em ISO-8601 com fuso `America/Sao_Paulo` explícito no domínio.

### 8.4 Dados e infraestrutura
- **PostgreSQL + Flyway**. Multi-tenant em **schema compartilhado com `company_id`** em toda tabela, mais Row-Level Security do Postgres como segunda barreira (ou filtro Hibernate). É simples de operar e escala bem para PMEs.
- **Auditoria append-only** (quem mudou o quê na escala). Hibernate Envers ou tabela própria de eventos.
- **Arquivos**: MinIO (S3-compatível) em dev, com criptografia e URL pré-assinada.
- **Auth**: Spring Security com **cookie httpOnly + SameSite** e proteção CSRF, porque o cliente é só web/PWA (ver 8.5). Token de acesso curto e refresh rotativo, ambos em cookie, nunca no `localStorage`. BCrypt/Argon2. Convite por e-mail para o primeiro acesso do funcionário.
- **Docker Compose** local: postgres, minio, mailpit (e-mail fake) e, na fase 3, ollama.
- Testes: JUnit + **Testcontainers**. O motor de regras merece testes tabelados ("dado este mês e esta escala, espero estas violações"), com casos nas viradas 15/12 → 16/12.

### 8.5 Frontend (decidido: React + PWA)

**Um único app React + TypeScript + Vite**, instalável como **PWA**. Sem app nativo e sem publicação em loja. As telas se adaptam ao papel de quem entra:
- **Admin e gestor**: pensado para desktop (a grade mensal precisa de tela larga), mas utilizável no tablet.
- **Funcionário**: mobile-first. Vê a escala do mês, a próxima folga e o próximo turno, envia atestado pela câmera (`<input type="file" accept="image/*,application/pdf" capture>`) e vê os avisos.

Bibliotecas sugeridas (a spec pode trocar, mas a escolha precisa ser registrada):

| Necessidade | Sugestão |
|---|---|
| Componentes e estilo | shadcn/ui + Tailwind CSS |
| Rotas | React Router (ou TanStack Router) |
| Dados do servidor (cache, revalidação, estados de carregamento) | TanStack Query |
| Formulários e validação | React Hook Form + Zod |
| Tipos da API | Gerados a partir do OpenAPI do backend (`openapi-typescript`), nunca escritos à mão |
| Grade mensal | Grade própria com TanStack Virtual (linhas virtualizadas) + dnd-kit (arrastar e soltar) |
| Datas | date-fns com fuso `America/Sao_Paulo` |
| PWA | `vite-plugin-pwa` (manifest + service worker) |
| Testes | Vitest + Testing Library; Playwright para os fluxos principais |

**A grade mensal** é a tela que decide o produto:
- Funcionários nas linhas e dias nas colunas, com nome e total de horas fixos na lateral e dias fixos no topo.
- Cores por tipo de dia (trabalho, repouso, férias, atestado, feriado), com legenda e sem depender só da cor (ícone ou letra também), por acessibilidade.
- Arrastar e soltar folgas e turnos; selecionar várias células e aplicar um turno de uma vez.
- Painel lateral de violações: clicar numa violação destaca as células envolvidas.
- Atalhos de teclado (setas, `T` trabalho, `F` folga, `Ctrl+Z` desfazer).
- Validação: a resposta do motor de regras vem do backend a cada alteração (com debounce). O frontend **nunca** reimplementa as regras.
- Precisa rodar liso com 200 funcionários × 31 dias.

**PWA:**
- Instalável no celular e no desktop.
- Offline **só para leitura**: a última escala vista fica em cache. Alterações exigem conexão.
- Avisos do app (in-app) no MVP. Notificação push no celular via Web Push pode entrar depois. No iPhone, ela só funciona com o PWA instalado na tela inicial.

**Auth no navegador:** como é só web, preferir **cookie httpOnly + SameSite** (sessão ou refresh token em cookie) com proteção CSRF, em vez de guardar JWT no `localStorage`. Isso substitui a opção "JWT + refresh" da seção 8.4 para o cliente web.

### 8.6 Hospedagem (decidido: VPS no Brasil)

**Uma VPS em datacenter no Brasil, com Cloudflare na frente, rodando em Docker Compose** (o mesmo arranjo do ambiente local).

Por que no Brasil: os atestados são dados de saúde (sensíveis, pela LGPD). A lei não proíbe servidor fora do país, mas a transferência internacional tem exigências próprias. Manter tudo aqui evita esse trabalho e é um argumento de venda para empresas de saúde.

**Arranjo do MVP:**

```
Internet → Cloudflare (DNS, TLS, WAF, rate limit, cache do frontend)
              │  só aceita conexões vindas da Cloudflare (firewall + Authenticated Origin Pulls)
              ▼
VPS Brasil ── Caddy ou Nginx (proxy reverso)
              ├── frontend (arquivos estáticos do build React)
              ├── backend Spring Boot (Java 25)
              ├── PostgreSQL (só na rede interna do Docker, porta nunca exposta)
              └── MinIO (atestados, criptografados; só na rede interna)
```

**Obrigatório desde o primeiro cliente:**
- **Backup diário automático** do PostgreSQL (`pg_dump`, ou WAL contínuo com pgBackRest) e do MinIO, **criptografado** e enviado para **fora da VPS**: outro provedor, também no Brasil. Guardar 30 dias.
- **Teste de restauração** mensal. Backup que nunca foi restaurado não conta.
- **Segredos** em variáveis de ambiente ou arquivo `.env` fora do repositório, com permissão restrita. Nunca no Git.
- **SSH** só por chave, sem login de root, fail2ban, atualizações de segurança automáticas, firewall liberando só 22 (restrito) e 443 (Cloudflare).
- **Monitoramento mínimo:** checagem de disponibilidade externa (health check do Spring Actuator), alerta de disco e memória, logs centralizados com rotação. Os logs não podem conter dados de atestado nem CPF completo.
- **Deploy** por pipeline (GitHub Actions): build, testes, imagem Docker publicada num registry e atualização na VPS com `docker compose pull && up -d`. A migração Flyway roda na subida do backend.

**Tamanho inicial sugerido:** 4 vCPU, 8 GB de RAM e 80 GB de SSD. É suficiente para dezenas de empresas pequenas e médias. Revisar quando chegar a 70% de uso.

**Quando sair da VPS única:** banco com mais carga ou exigência de alta disponibilidade (cliente pedindo SLA). Os primeiros passos seriam o PostgreSQL gerenciado e um armazenamento de objetos gerenciado, ambos em região Brasil. A aplicação não muda, porque já fala com o banco por URL e com o MinIO pela API S3.

**IA local (fase 3):** não roda nesta VPS. Um modelo de linguagem precisa de mais memória e, de preferência, GPU. Quando chegar a hora, será um servidor separado, também no Brasil, acessado só pela rede privada.

---

## 9. Escopo por fase

**MVP (fase 1): escala legalmente consciente**
- Login e papéis; o platform admin cadastra a empresa e o admin dela
- Unidades e setores; gestor com acesso limitado aos setores atribuídos
- Assinatura por empresa: plano, limite de funcionários ativos, teste grátis e status, geridos pelo platform admin; cobrança por fora (seção 6.7)
- CRUD de unidade, setor, funcionário, turno, padrão de escala e feriados (nacionais pré-carregados, locais manuais)
- Importação de funcionários por planilha (.xlsx/.csv) com prévia e convites opcionais (seção 6.6)
- Gerar, editar, validar e publicar a escala mensal, com versionamento
- Motor de regras com vigência (42 h → 40 h, 2 repousos, interjornada, domingo, média do mês na 12x36)
- Parâmetros da convenção coletiva por empresa (lista fechada, com vigência e limites legais)
- Do piloto (seção 11.4): ciclo com código de turno por dia e variante de horário em domingo e feriado, início de semana configurável, **cobertura mínima por turno e tipo de dia**, café escalonado, saldo e fila de feriados, regra de no máximo 6 dias seguidos
- Funcionário vê a escala e envia atestado; admin aprova
- Exportar a escala em PDF/Excel (o quadro de revezamento sujeito à fiscalização)
- Notificações no app e por e-mail (escala publicada, escala alterada, atestado aprovado ou recusado)

**Fase 2: operação da escala**
- Trocas de turno entre funcionários, notificação por WhatsApp
- Empréstimo de funcionário entre setores; aprovação em dois níveis (gestor monta, admin aprova)
- Solver (Timefold) para sugerir a escala respeitando regras, cobertura e preferências
- Escala-base replicável ("copiar dezembro para janeiro")

**Fase 3: assistente**
- LLM local para comandos em linguagem natural e leitura de atestado
- Exportação para folha de pagamento

**Fora de escopo (por decisão):** registro de ponto, espelho, banco de horas, AFD/AEJ, REP-P.

---

## 10. Decisões e perguntas em aberto

### 10.1 Decididas (21/12/2026)

| Tema | Decisão |
|---|---|
| Nome | **EasyEscala** (antes EasyPonto, trocado porque o produto não faz registro de ponto) |
| Escopo | Só escala. Registro de ponto fora do escopo (seção 2) |
| Turno partido | Depende da empresa (configuração `allowSplitShift`) |
| Alterar escala publicada | Exige motivo, gera nova versão e notifica só os afetados |
| Canal de notificação | App + e-mail no MVP; WhatsApp depois. O envio passa por uma porta `NotificationSender` com um adaptador por canal (`InAppNotificationSender`, `EmailNotificationSender`), então o WhatsApp entra como mais um adaptador. E-mail assíncrono (evento `ScheduleRevised`, depois do commit) para não travar a alteração se o SMTP falhar. Em dev, Mailpit |
| Primeiro acesso | Convite por e-mail (seção 6.5) |
| Público-alvo | Qualquer empresa que trabalhe com escala, de qualquer setor e tamanho (o posto é só um exemplo) |
| Gestor e setores | Gestor (`MANAGER`) no MVP, com acesso só aos setores atribuídos. A escala é montada por setor (seção 3) |
| Importação de funcionários | Por planilha (.xlsx/.csv) já no MVP, com prévia, erros por linha e convites opcionais (seção 6.6) |
| Frontend | React + TypeScript + Vite, um único app instalável como PWA; sem app nativo (seção 8.5) |
| Hospedagem | VPS em datacenter no Brasil, com Cloudflare na frente e Docker Compose; backup diário criptografado fora da VPS (seção 8.6) |
| Cliente piloto | Posto Itobi (empresa real). Escala hoje é combinada de boca; método inegociável (seção 11.4) |
| Severidade das regras | Regra trabalhista **avisa, nunca impede**; publicar com aviso grave exige confirmação, e avisos recorrentes podem ser marcados como conhecidos. Só o fisicamente impossível impede salvar (seção 5) |
| Cobrança | Assinatura mensal por funcionário ativo. MVP só controla plano, limite, teste de 30 dias e status; a cobrança é feita por fora (seção 6.7) |
| Convenção coletiva | Editável por empresa no MVP, lista fechada de parâmetros com padrão CLT e limites legais (seção 5, "Parâmetros da convenção coletiva") |
| Valores em R$ | **Só horas planejadas.** Sem salário, divisor, adicionais em reais nem reflexo no DSR. O sistema mostra horas normais, horas noturnas (reduzidas), horas além do limite do mês e horas em feriado/repouso, separadas por categoria, para a folha calcular os valores. Se um dia entrar, entra como exportação para a folha, não como cálculo próprio |

### 10.2 Em aberto

Nenhuma decisão de produto ou arquitetura em aberto. Falta apenas a **validação com o cliente piloto** (seção 11), que pode confirmar ou ajustar prioridades antes da spec.

---

## 11. Validação com o cliente piloto (Posto Itobi)

O Posto Itobi é uma empresa real e acessível: é o **cliente piloto**. O objetivo é **uma conversa de 30 a 45 minutos antes da spec**, com quem monta a escala hoje, para confirmar que o MVP resolve a dor certa. Não é para vender nem mostrar solução: é para ouvir.

### 11.1 Roteiro da conversa

**Como é hoje**
1. Quem monta a escala? Quanto tempo leva por mês?
2. Onde ela é feita (planilha, papel, WhatsApp, sistema)? Pode mostrar a última? *(Pedir uma cópia, sem dados pessoais, ou tirar foto: é o melhor material para a spec.)*
3. Quantos funcionários, em quantos turnos e com quais escalas (12x36 na pista? 5x2 no escritório? loja de conveniência)?
4. Como os funcionários ficam sabendo da escala? E quando ela muda?

**Dores**
5. O que mais dá errado? (Esquecer folga, alguém trabalhando demais, troca de última hora, falta sem aviso, turno descoberto.)
6. Na última vez que a escala mudou no meio do mês, o que aconteceu e como foi avisado?
7. Como chegam os atestados hoje? Onde ficam guardados?

**Lei e regras**
8. Já ajustaram a escala para as 42 h e os 2 repousos (EC 141, desde 16/12/2026)? Quem orientou (contador, sindicato)?
9. Existe convenção coletiva do sindicato dos frentistas? Ela fala de intervalo, feriado na 12x36, domingo? *(Pedir uma cópia: alimenta os parâmetros da convenção.)*
10. Já tiveram fiscalização ou ação trabalhista por jornada?

**Uso e valor**
11. Os frentistas têm celular e e-mail? Usariam um app para ver a escala?
12. Quem mais precisaria acessar (dono, gerente, contador)?
13. Se isso resolvesse o problema, quanto pagariam por mês? *(Ou: quanto custa hoje o tempo gasto e os erros.)*

### 11.2 O que observar e levar para a spec

| Se ouvir... | Impacto |
|---|---|
| "Os frentistas não têm e-mail" | Reforça o funcionário sem acesso (já previsto). Pode antecipar o login por CPF ou o aviso por WhatsApp |
| "Mudamos a escala toda semana" | O fluxo de alteração com motivo precisa ser muito rápido. Talvez notificação em lote |
| "O problema é cobrir falta de última hora" | Cobertura mínima e sugestão de substituto podem subir da fase 2 para o MVP |
| "Quem monta é o contador / escritório de fora" | Novo perfil: um usuário que atende várias empresas. Afeta `Membership` |
| "Não sabíamos da EC 141" | O motor de regras com explicação é o argumento de venda principal |
| "Usamos o sistema X" | Pesquisar o concorrente antes da spec |

### 11.3 Combinados com o piloto
- **Acesso antecipado gratuito** durante o piloto, em troca de feedback quinzenal.
- **Dados reais só com aceite:** termo simples de uso dos dados no piloto (LGPD), mesmo sendo gratuito.
- **Critério de sucesso** combinado antes: por exemplo, "montar a escala do mês em menos de 30 minutos, com as folgas fixas e os feriados resolvidos, e todos os frentistas sabendo a escala do mês".

### 11.4 Como o Posto Itobi trabalha hoje (relato de 21/12/2026)

**O método deles é inegociável** (o horário é bom para empresa e funcionários). O EasyEscala precisa **gerar exatamente esse modelo**, não trocá-lo por outro.

**Hoje não existe planilha nem papel: a escala é combinada de boca.** Isso significa que, no piloto, a escala será montada do zero no EasyEscala, e não importada. E a exportação impressa (PDF para pendurar no posto) é tão importante quanto o app.

**Funcionamento:**
- Segunda a sábado das 05:00 às 21:00; domingo e feriado das 06:00 às 21:00.
- Dois turnos de frentista: **manhã** (05:00–13:00; 06:00–13:00 em domingo e feriado) e **tarde** (13:00–21:00).
- Todo frentista tem **1 h de café** (intervalo intrajornada), escalonada para a pista não ficar vazia: manhã às 08:00, 09:00 ou 10:00; tarde às 14:00, 15:00 ou 16:00.
- **Rodízio semanal:** a semana da escala começa no **sábado**. Todo sábado, quem estava de manhã passa para a tarde e vice-versa.
- **Equipe da manhã na semana:** trabalha sábado de manhã, folga no domingo e tem **mais 1 folga** num dia útil.
- **Equipe da tarde na semana:** trabalha sábado à tarde e **cobre o domingo inteiro**, dividida ao meio (com 4 pessoas: 2 de manhã e 2 à tarde). Tem **2 folgas** em dias úteis.
- **Dor principal:** não conseguem definir **as folgas fixas do mês** nem **a rotação de feriados**.

**Checagem legal do modelo (pelo relato; confirmar com o posto):**

| Regra | Situação | Comentário |
|---|---|---|
| 2 repousos por semana (EC 141) | ✅ | Todos têm 2 folgas por semana (manhã: domingo + 1; tarde: 2 dias úteis) |
| Limite semanal de 42 h (e 40 h em 2027) | ✅ | 5 dias × 7 h = cerca de 35 h por semana |
| Intervalo de 1 h em jornada acima de 6 h | ✅ | O "café" de 1 h cumpre o intervalo |
| Domingo de folga (comércio: 1 a cada 3 semanas) | ✅ | Cada um folga um domingo a cada 2 semanas |
| **Interjornada de 11 h: sábado → domingo** | ⚠️ **Fora da regra (acordo entre os funcionários)** | Quem faz sábado à tarde (sai às 21:00) e domingo de manhã (entra às 06:00) descansa só **9 h** |
| **Interjornada de 11 h: troca de sábado** | ⚠️ **Fora da regra (acordo entre os funcionários)** | Quem estava à tarde sai sexta às 21:00 e entra sábado às 05:00: só **8 h**, a não ser que tenha folgado na sexta |
| **No máximo 6 dias seguidos** | ⚠️ **Depende de onde caem as folgas** | Ex.: folga da semana da manhã na segunda e folgas da semana da tarde na quinta e na sexta seguintes dão 9 dias seguidos. Este é exatamente o problema de "folga fixa" que eles sentem |

**Confirmado pelo posto (21/12/2026):** a dupla do domingo de manhã é a mesma que trabalhou até 21:00 no sábado, e esses arranjos são **acordo entre os funcionários**. Decisão: o sistema **avisa, não impede** (ver "Severidade das regras", seção 5). Os avisos recorrentes podem ser marcados como conhecidos, com o motivo "acordo entre os frentistas".

Um ponto para o posto saber, que o texto do aviso deve deixar claro: pela jurisprudência, o descanso de 11 h não pode ser dispensado por acordo individual. As horas que faltaram para completar as 11 h podem ser cobradas como hora extra depois (OJ 355 SDI-1 do TST). O risco é da empresa, e a decisão também. Ajustes possíveis que preservam o método, se um dia quiserem:
- folga da sexta para quem passa da tarde para a manhã;
- a dupla do domingo de manhã sair mais cedo no sábado (ex.: às 19:00, para entrar às 06:00);
- a dupla do domingo de manhã vir da equipe da manhã.

**Como o EasyEscala modela isso (sem nada específico para posto):**
- **Padrão de 14 dias ancorado num sábado** (`scheduleWeekStart = SATURDAY`). Cada funcionário recebe o mesmo ciclo, deslocado em 7 dias conforme a equipe em que começa. Exemplo de um frentista (M = manhã, T = tarde, TD-M e TD-T = domingo de manhã ou de tarde, F = folga):
  `[M, F, M, M, F*, M, M,  T, TD-M, T, F*, T, F*, T]`, onde `F*` são as folgas fixas escolhidas para ele.
- **Folgas fixas do mês:** o admin escolhe, por funcionário, o dia útil fixo de folga em cada uma das duas semanas do ciclo. O gerador projeta isso no mês inteiro e o motor valida (6 dias seguidos, interjornada, cobertura). Com a sugestão automática da fase 2, o sistema propõe as folgas.
- **Divisão do domingo:** regra de cobertura por turno em domingo e feriado (ex.: "domingo: 2 na manhã, 2 na tarde"). O gerador alterna quem pega a manhã e quem pega a tarde no domingo.
- **Café escalonado:** cada turno trabalhado tem um **horário de intervalo atribuído**, escolhido entre as faixas do turno (`breakSlots`: 08/09/10 ou 14/15/16). O sistema distribui os horários para que no máximo N pessoas estejam no café ao mesmo tempo, e alerta quando a pista ficaria com menos de X frentistas.
- **Rotação de feriados:**
  - Para cada feriado do mês, o admin define quantos frentistas por turno precisa (ou usa a regra de domingo).
  - O sistema sugere quem trabalha pela **fila de justiça**: quem trabalhou menos feriados no ano, e quem não trabalhou o último, vem primeiro.
  - Cada feriado trabalhado gera **1 folga compensatória devida** num **saldo de feriados** do funcionário (em dias, não em R$). O admin marca a folga num dia da escala, e o saldo baixa. O sistema alerta sobre folga devida há mais de X dias. Se não houver folga, o feriado fica marcado como "a pagar em dobro" para a folha.
  - Feriado que cai na folga do funcionário não gera nada (ele não trabalhou).
  - A convenção coletiva dos frentistas pode ter regra própria de feriado. Ela entra como parâmetro (`holidayCompensation`: `DAY_OFF_1_TO_1` padrão, ou o que a convenção disser).

**Ajustes que este relato traz ao MVP:**
1. Ciclo com código de turno por posição (não só trabalha/folga) e variante de horário em domingo e feriado.
2. Início da semana configurável.
3. Cobertura mínima por turno e tipo de dia (**sobe da fase 2 para o MVP**: a divisão do domingo depende dela).
4. Horário de café escalonado por turno.
5. Saldo e fila de feriados.
6. Regra de no máximo 6 dias seguidos.

**Pedir ao posto:** a convenção coletiva dos frentistas (regras de feriado e intervalo), a escala de uma semana real, quantos frentistas há em cada equipe e o calendário de feriados municipais.

---

## 12. Fontes consultadas

- EC 141/2026: [TV Senado](https://www12.senado.leg.br/tv/programas/noticias-1/2026/10/fim-da-escala-6x1-emenda-e-promulgada-e-preve-jornada-de-40-horas-sem-reducao-salarial) · [Barbieri Advogados](https://www.barbieriadvogados.com/escala-6x1/) · [GreenLegis](https://blog.greenlegis.com.br/artigos/fim-da-escala-6x1-calendario-vigencia) · [Sijur](https://www.sijur.com.br/ferramentas/calculadora-fim-da-escala-6x1/) · [Migalhas](https://www.migalhas.com.br/depeso/467497/ec-141-26-e-fim-da-escala-6x1-mudanca-e-riscos-para-as-empresas)
- Portaria MTE 2.041/2026: [Pontotel](https://www.pontotel.com.br/portaria-mte-2041/) · [Senior](https://documentacao.senior.com.br/exigenciaslegais/noticias/trabalhista-previdenciaria/2026/2026-11-26-trabalhista-portaria-mte-no-2-041-2026-escala-5x2-tem-normas-complementares/) · [Retificação (Semesp)](https://www.semesp.org.br/wp-content/uploads/2026/11/comunicado-retificacao-portaria-mte-2041.pdf) · [FIERGS](https://www.fiergs.org.br/sites/default/files/paragraph--files/informe_contrab_-_portaria_mte_2041-2026.pdf)
- Portaria 671/2021 (REP): [Addtime](https://www.addtime.com.br/blog/portaria-671-controle-de-ponto-2026/) · [TOTVS](https://tdn.totvs.com.br/download/attachments/687154425/Webinar%2013-09%20Portaria_671_Jornadas%20Protheus%20%282%29.pdf?api=v2)
- Feriado trabalhado (Lei 605/49 art. 9º, Súmula 146 do TST): [ConJur](https://www.conjur.com.br/2023-nov-02/pratica-trabalhista-trabalho-feriado-folga-compensatoria-ou-pagamento-dobro//?print=1) · [TRT-3](https://portal.trt3.jus.br/internet/conheca-o-trt/comunicacao/noticias-juridicas/trabalho-em-feriado-compensado-com-folga-em-outro-dia-nao-e-remunerado-em-dobro) · [Jornal Contábil](https://jornalcontabil.com.br/noticia/clt-se-nao-houver-folga-trabalho-prestado-em-feriado-deve-ser-pago-em-dobro/)
- Escala 12x36 e concorrente: [escala.app](https://escala.app/escala-de-trabalho/escala-12x36/)
- A página do JusBrasil sobre a EC 141 bloqueou o acesso automatizado (403) e não foi lida.

**Pendências de verificação no texto oficial:** artigo exato da regra de domingo na 2.041 (5º ou 11), fórmula da média mensal do art. 8º, redação retificada do art. 4º §3º, e se as regras de domingo se aplicam à 12x36 (a CNI contesta, e há liminar parcial no STF de nov/2026).
