SELECT set_config('app.bypass_rls', 'on', true);

ALTER TABLE establishments
    ADD COLUMN state       varchar(2),
    ADD COLUMN city        varchar(120),
    ADD COLUMN archived_at timestamptz,
    ADD COLUMN archived_by uuid REFERENCES users (id),
    ADD COLUMN version     bigint NOT NULL DEFAULT 0;

UPDATE establishments e
SET state = c.state,
    city  = c.city
FROM companies c
WHERE c.id = e.company_id;

ALTER TABLE establishments
    ALTER COLUMN state SET NOT NULL,
    ALTER COLUMN city SET NOT NULL,
    ADD CONSTRAINT ck_establishments_state CHECK (state ~ '^[A-Z]{2}$');

CREATE UNIQUE INDEX uq_establishments_name ON establishments (company_id, lower(name));

ALTER TABLE departments
    ADD COLUMN archived_at timestamptz,
    ADD COLUMN archived_by uuid REFERENCES users (id),
    ADD COLUMN version     bigint NOT NULL DEFAULT 0;

CREATE UNIQUE INDEX uq_departments_name ON departments (establishment_id, lower(name));

CREATE TABLE labor_policies (
    id                 uuid PRIMARY KEY,
    valid_from         date         NOT NULL,
    valid_to           date,
    weekly_hours_limit numeric(4, 1) NOT NULL CHECK (weekly_hours_limit > 0),
    legal_source       varchar(200) NOT NULL,
    CONSTRAINT uq_labor_policies_valid_from UNIQUE (valid_from),
    CONSTRAINT ck_labor_policies_period CHECK (valid_to IS NULL OR valid_to >= valid_from)
);

INSERT INTO labor_policies (id, valid_from, valid_to, weekly_hours_limit, legal_source)
VALUES ('6f0c2a64-1d6e-4c55-9d0a-0b9a5f6a4401', DATE '1988-10-05', DATE '2026-12-15', 44.0,
        'Constituição Federal, art. 7º, XIII'),
       ('6f0c2a64-1d6e-4c55-9d0a-0b9a5f6a4402', DATE '2026-12-16', DATE '2027-12-15', 42.0,
        'Emenda Constitucional 141/2026'),
       ('6f0c2a64-1d6e-4c55-9d0a-0b9a5f6a4403', DATE '2027-12-16', NULL, 40.0,
        'Emenda Constitucional 141/2026');

REVOKE INSERT, UPDATE, DELETE ON labor_policies FROM ${app-role};
