# Tarefa 22: Revisão: reenvio de eventos incompletos e aviso do teste idempotente

| Campo | Valor |
|---|---|
| Depende de | 21 |
| Paralelizável | não |
| Requisitos | RF-05, RF-07, RF-16 (`revisao.md`: importante 1) |
| Techspec | seção 3 |

## Objetivo

Eventos cuja entrega falhou (e-mail de convite, redefinição, aviso do teste) são reenviados automaticamente, sem duplicar avisos.

## Arquivos

- **Criar:**
  - backend/.../shared/events/FailedEventResubmitter.java (job) + teste
- **Alterar:**
  - backend/.../billing/service/TrialMilestoneListener.java
  - backend/src/main/resources/application.yml
- **Não tocar:** migrations já existentes, `.env`

## Passos

1. Job agendado que chama `FailedEventPublications.resubmit(...)` (Spring Modulith 2.2), com intervalo e idade mínima configuráveis.
2. `TrialMilestoneListener`: não gravar de novo o aviso de um admin que já o recebeu para o mesmo marco.

## Testes

- [x] Publicação incompleta é reenviada pelo job
- [x] Reenvio do aviso do teste não duplica a notificação

## Critérios de pronto

- [x] Comando de verificação passa: `cd backend && ./mvnw verify`
- [x] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [x] Commit na branch `feat/fundacao`

## Notas

- Spring Modulith 2.2 marca como `FAILED` a publicação cujo ouvinte lança erro. O `FailedEventResubmitter` (a cada `easyescala.events.resubmit-interval`, 5 min) reenvia as falhas com mais de `resubmit-min-age` (1 min). `spring.modulith.events.staleness` (15 min) marca como falha a publicação presa em PUBLISHED/PROCESSING/RESUBMITTED (ex.: queda do backend no meio do envio), e ela entra no próximo reenvio.
- Convite e redefinição já geravam um token novo a cada entrega; o reenvio usa isso.
- Aviso do teste: para cada admin, se o aviso daquele marco (mesmo título) já existe, pula; senão manda o e-mail e só depois grava o aviso. Um reenvio não duplica o aviso; o pior caso é um e-mail repetido se a gravação falhar logo depois do envio.
- Só uma instância do backend no MVP: com várias, o reenvio precisaria de trava (ex.: ShedLock), anotado para quando houver.
- Verificação: `./mvnw verify` com 188 testes passando e 96,5% de linhas.
