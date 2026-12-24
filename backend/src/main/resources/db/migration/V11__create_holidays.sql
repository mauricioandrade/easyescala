CREATE TABLE national_holidays (
    id   uuid PRIMARY KEY,
    date date        NOT NULL,
    name varchar(80) NOT NULL,
    CONSTRAINT uq_national_holidays_date UNIQUE (date)
);

INSERT INTO national_holidays (id, date, name)
SELECT gen_random_uuid(), make_date(year, fixed.month, fixed.day), fixed.name
FROM generate_series(2026, 2030) AS year
CROSS JOIN (VALUES (1, 1, 'Confraternização Universal'),
                   (4, 21, 'Tiradentes'),
                   (5, 1, 'Dia do Trabalho'),
                   (9, 7, 'Independência do Brasil'),
                   (10, 12, 'Nossa Senhora Aparecida'),
                   (11, 2, 'Finados'),
                   (11, 15, 'Proclamação da República'),
                   (11, 20, 'Dia Nacional de Zumbi e da Consciência Negra'),
                   (12, 25, 'Natal')) AS fixed (month, day, name);

INSERT INTO national_holidays (id, date, name)
VALUES (gen_random_uuid(), DATE '2026-04-03', 'Sexta-feira Santa'),
       (gen_random_uuid(), DATE '2027-03-26', 'Sexta-feira Santa'),
       (gen_random_uuid(), DATE '2028-04-14', 'Sexta-feira Santa'),
       (gen_random_uuid(), DATE '2029-03-30', 'Sexta-feira Santa'),
       (gen_random_uuid(), DATE '2030-04-19', 'Sexta-feira Santa');

REVOKE INSERT, UPDATE, DELETE ON national_holidays FROM ${app-role};

CREATE TABLE establishment_holidays (
    id               uuid PRIMARY KEY,
    company_id       uuid        NOT NULL REFERENCES companies (id),
    establishment_id uuid        NOT NULL REFERENCES establishments (id),
    date             date        NOT NULL,
    name             varchar(80) NOT NULL,
    scope            varchar(10) NOT NULL CHECK (scope IN ('STATE', 'MUNICIPAL')),
    created_by       uuid REFERENCES users (id),
    created_at       timestamptz NOT NULL,
    CONSTRAINT uq_establishment_holidays_date UNIQUE (establishment_id, date)
);

CREATE INDEX ix_establishment_holidays_company ON establishment_holidays (company_id);

ALTER TABLE establishment_holidays ENABLE ROW LEVEL SECURITY;
ALTER TABLE establishment_holidays FORCE ROW LEVEL SECURITY;
CREATE POLICY establishment_holidays_tenant_isolation ON establishment_holidays
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());
