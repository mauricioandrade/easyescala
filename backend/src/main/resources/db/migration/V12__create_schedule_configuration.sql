CREATE TABLE schedule_settings (
    company_id uuid PRIMARY KEY REFERENCES companies (id),
    week_start smallint NOT NULL DEFAULT 1 CHECK (week_start BETWEEN 1 AND 7),
    commerce   boolean  NOT NULL DEFAULT false,
    version    bigint   NOT NULL
);

CREATE TABLE shifts (
    id                  uuid PRIMARY KEY,
    company_id          uuid        NOT NULL REFERENCES companies (id),
    code                varchar(6)  NOT NULL,
    name                varchar(60) NOT NULL,
    start_minute        int         NOT NULL CHECK (start_minute BETWEEN 0 AND 1439),
    end_minute          int         NOT NULL CHECK (end_minute BETWEEN 0 AND 1439),
    sunday_start_minute int CHECK (sunday_start_minute BETWEEN 0 AND 1439),
    sunday_end_minute   int CHECK (sunday_end_minute BETWEEN 0 AND 1439),
    break_minutes       int         NOT NULL CHECK (break_minutes >= 0),
    break_slot_minutes  int[]       NOT NULL DEFAULT '{}',
    archived_at         timestamptz,
    created_at          timestamptz NOT NULL,
    version             bigint      NOT NULL,
    CONSTRAINT ck_shifts_times CHECK (start_minute <> end_minute),
    CONSTRAINT ck_shifts_sunday_times CHECK (
        (sunday_start_minute IS NULL AND sunday_end_minute IS NULL)
        OR (sunday_start_minute IS NOT NULL AND sunday_end_minute IS NOT NULL
            AND sunday_start_minute <> sunday_end_minute))
);

CREATE UNIQUE INDEX uq_shifts_active_code ON shifts (company_id, lower(code)) WHERE archived_at IS NULL;

CREATE TABLE schedule_patterns (
    id                   uuid PRIMARY KEY,
    company_id           uuid        NOT NULL REFERENCES companies (id),
    name                 varchar(60) NOT NULL,
    twelve_by_thirty_six boolean     NOT NULL DEFAULT false,
    archived_at          timestamptz,
    created_at           timestamptz NOT NULL,
    version              bigint      NOT NULL
);

CREATE UNIQUE INDEX uq_schedule_patterns_name ON schedule_patterns (company_id, lower(name));

CREATE TABLE schedule_pattern_positions (
    pattern_id uuid NOT NULL REFERENCES schedule_patterns (id) ON DELETE CASCADE,
    company_id uuid NOT NULL REFERENCES companies (id),
    position   int  NOT NULL CHECK (position BETWEEN 0 AND 55),
    shift_id   uuid REFERENCES shifts (id),
    CONSTRAINT pk_schedule_pattern_positions PRIMARY KEY (pattern_id, position)
);

CREATE TABLE coverage_requirements (
    id            uuid PRIMARY KEY,
    company_id    uuid   NOT NULL REFERENCES companies (id),
    department_id uuid   NOT NULL,
    shift_id      uuid   NOT NULL REFERENCES shifts (id),
    weekday       int    NOT NULL CHECK (weekday >= 0),
    saturday      int    NOT NULL CHECK (saturday >= 0),
    sunday        int    NOT NULL CHECK (sunday >= 0),
    holiday       int    NOT NULL CHECK (holiday >= 0),
    version       bigint NOT NULL,
    CONSTRAINT uq_coverage_requirements UNIQUE (department_id, shift_id)
);

CREATE INDEX ix_coverage_requirements_company ON coverage_requirements (company_id);

DO $$
DECLARE
    tenant_table text;
BEGIN
    FOREACH tenant_table IN ARRAY ARRAY['schedule_settings', 'shifts', 'schedule_patterns',
                                        'schedule_pattern_positions', 'coverage_requirements']
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tenant_table);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tenant_table);
        EXECUTE format('CREATE POLICY %I ON %I USING (rls_bypassed() OR company_id = current_company_id()) '
                       || 'WITH CHECK (rls_bypassed() OR company_id = current_company_id())',
                       tenant_table || '_tenant_isolation', tenant_table);
    END LOOP;
END;
$$;
