CREATE EXTENSION IF NOT EXISTS btree_gist;

CREATE TABLE pattern_assignments (
    id          uuid PRIMARY KEY,
    company_id  uuid        NOT NULL REFERENCES companies (id),
    employee_id uuid        NOT NULL,
    pattern_id  uuid        NOT NULL REFERENCES schedule_patterns (id),
    anchor_date date        NOT NULL,
    valid_from  date        NOT NULL,
    valid_to    date,
    created_by  uuid REFERENCES users (id),
    created_at  timestamptz NOT NULL,
    CONSTRAINT ck_pattern_assignments_period CHECK (valid_to IS NULL OR valid_to >= valid_from),
    CONSTRAINT ex_pattern_assignments_overlap EXCLUDE USING gist (
        employee_id WITH =,
        daterange(valid_from, valid_to, '[]') WITH &&)
);

CREATE INDEX ix_pattern_assignments_company_employee ON pattern_assignments (company_id, employee_id, valid_from);
CREATE INDEX ix_pattern_assignments_pattern ON pattern_assignments (pattern_id);

CREATE TABLE pattern_assignment_overrides (
    assignment_id uuid NOT NULL REFERENCES pattern_assignments (id) ON DELETE CASCADE,
    company_id    uuid NOT NULL REFERENCES companies (id),
    position      int  NOT NULL CHECK (position BETWEEN 0 AND 55),
    shift_id      uuid REFERENCES shifts (id),
    CONSTRAINT pk_pattern_assignment_overrides PRIMARY KEY (assignment_id, position)
);

CREATE TABLE holiday_balance_openings (
    id                      uuid PRIMARY KEY,
    company_id              uuid        NOT NULL REFERENCES companies (id),
    employee_id             uuid        NOT NULL,
    as_of                   date        NOT NULL,
    owed_days               int         NOT NULL CHECK (owed_days >= 0),
    holidays_worked_in_year int         NOT NULL CHECK (holidays_worked_in_year >= 0),
    note                    varchar(500),
    created_by              uuid REFERENCES users (id),
    created_at              timestamptz NOT NULL
);

CREATE INDEX ix_holiday_balance_openings_employee
    ON holiday_balance_openings (company_id, employee_id, created_at);

DO $$
DECLARE
    tenant_table text;
BEGIN
    FOREACH tenant_table IN ARRAY ARRAY['pattern_assignments', 'pattern_assignment_overrides',
                                        'holiday_balance_openings']
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tenant_table);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tenant_table);
        EXECUTE format('CREATE POLICY %I ON %I USING (rls_bypassed() OR company_id = current_company_id()) '
                       || 'WITH CHECK (rls_bypassed() OR company_id = current_company_id())',
                       tenant_table || '_tenant_isolation', tenant_table);
    END LOOP;
END;
$$;
