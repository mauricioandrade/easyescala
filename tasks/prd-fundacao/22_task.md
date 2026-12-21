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
  - backend/.../shared/events/IncompleteEventResubmitter.java (job) + teste
- **Alterar:**
  - backend/.../billing/service/TrialMilestoneListener.java
  - backend/src/main/resources/application.yml
- **Não tocar:** migrations já existentes, `.env`

## Passos

1. Job agendado que chama `IncompleteEventPublications.resubmitIncompletePublicationsOlderThan(...)`, com intervalo e idade mínima configuráveis.
2. `TrialMilestoneListener`: não gravar de novo o aviso de um admin que já o recebeu para o mesmo marco.

## Testes

- [ ] Publicação incompleta é reenviada pelo job
- [ ] Reenvio do aviso do teste não duplica a notificação

## Critérios de pronto

- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Cobertura ≥ 80% e regras de `.agents/rules/` seguidas
- [ ] Commit na branch `feat/fundacao`

## Notas

—
