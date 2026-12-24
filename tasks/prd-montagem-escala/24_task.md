# Tarefa 24: E2E do fluxo principal

| Campo | Valor |
|---|---|
| Depende de | 17 a 23 |
| Paralelizável | não |
| Requisitos | Fluxos 1 a 3 do PRD |
| Techspec | seção 9 (E2E) |

## Objetivo

Um teste Playwright cobre o fluxo do piloto de ponta a ponta.

## Arquivos

- **Criar:**
  - e2e/tests/escala.spec.ts
  - e2e/support/escala.ts
- **Alterar:** —
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. Admin configura início da semana no sábado, turnos M e T com faixas de café, o padrão de 14 dias e cobertura 2/2.
2. Cadastra 4 frentistas (helpers da feature anterior), atribui o padrão com folgas fixas.
3. Gera fevereiro/2027, vê o aviso de interjornada sáb→dom, marca como conhecido, aplica a fila de um feriado (cadastrar um municipal no mês) e publica confirmando os avisos restantes.
4. Gestor de outro setor não vê a escala.

## Testes

- [x] escala.spec.ts verde duas vezes seguidas

## Critérios de pronto

- [x] V10–V14 aplicadas pelo usuário
- [x] Backend e frontend rodando
- [x] Comando de verificação passa: `cd e2e && npx playwright test`
- [x] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Pedir ao usuário para aplicar as migrations e subir o ambiente antes de rodar.

- Feito: o teste passou contra o backend real e o banco local, duas vezes seguidas sozinho e uma vez com a suíte inteira.
- O teste achou um defeito: a sugestão do feriado preenchia os turnos na ordem do id, que é aleatório. Agora segue o código do turno, como na grade (`HolidayQueueShiftOrderIT`).
- Cada execução deixa uma empresa fictícia no banco local (`@e2e.easyescala.local`).
