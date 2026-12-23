# Tarefa 2: company: V11, feriados nacionais e locais e HolidayCalendar

| Campo | Valor |
|---|---|
| Depende de | — |
| Paralelizável | sim (com 1, 3, 4) |
| Requisitos | RF-08 |
| Techspec | seções 3 (Feriados), 4 e 5 (Configuração) |

## Objetivo

Feriados nacionais carregados (2026–2030), feriados estaduais e municipais por unidade e a API pública `HolidayCalendar` para o `scheduling`.

## Arquivos

- **Criar:**
  - backend/src/main/resources/db/migration/V11__create_holidays.sql
  - backend/src/main/java/br/com/easyescala/company/HolidayCalendar.java
  - backend/src/main/java/br/com/easyescala/company/HolidayView.java
  - backend/src/main/java/br/com/easyescala/company/data/ (NationalHoliday, EstablishmentHoliday, repositórios)
  - backend/src/main/java/br/com/easyescala/company/service/HolidayService.java
  - backend/src/main/java/br/com/easyescala/company/web/v1/HolidayControllerV1.java (+ DTOs)
  - backend/src/test/java/br/com/easyescala/company/HolidayIT.java
  - backend/src/test/java/br/com/easyescala/company/HolidayIsolationIT.java
- **Alterar:**
  - backend/src/main/java/br/com/easyescala/identity/web/SecurityConfig.java (`GET /holidays` admin e gestor; escrita admin)
  - backend/src/test/java/br/com/easyescala/company/RlsIT.java
- **Não tocar:** migrations já aplicadas (V1–V9), `.env`

## Passos

1. `V11`: `national_holidays` (global, só `SELECT`) com seed 2026–2030 (datas fixas + Sexta-feira Santa); `establishment_holidays` com RLS e único `(establishment_id, date)`.
2. `HolidayCalendar.holidaysFor(companyId, establishmentId, from, to)` → nacionais + locais da unidade.
3. `GET /api/v1/holidays?establishmentId=&year=`, `POST /api/v1/holidays`, `DELETE /api/v1/holidays/{id}` com erros da techspec §5 (`409 holiday-exists`, `422 national-holiday`).
4. Auditoria `holiday.created` e `holiday.deleted`.

## Testes

- [ ] HolidayIT: empresa nova vê 25/12 e 01/01; feriado municipal da unidade Principal não aparece na Filial; data repetida → 409; data de feriado nacional → 422; remover
- [ ] HolidayIsolationIT: unidade de outra empresa → 404; gestor tentando criar → 404
- [ ] RlsIT cobre `establishment_holidays`

## Critérios de pronto

- [ ] RF-08 atendido
- [ ] `V11` criada e não aplicada no banco local
- [ ] Comando de verificação passa: `cd backend && ./mvnw verify`
- [ ] Commit na branch `feat/montagem-escala` (Conventional Commits, em inglês)

## Notas

Referência: `company/web/v1/EstablishmentControllerV1`. Sexta-feira Santa: 03/04/2026, 26/03/2027, 14/04/2028, 30/03/2029, 19/04/2030. Carnaval e Corpus Christi não entram (ponto facultativo).
