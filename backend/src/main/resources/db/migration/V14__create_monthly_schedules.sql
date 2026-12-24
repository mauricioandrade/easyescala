CREATE TABLE monthly_schedules (
    id                   uuid PRIMARY KEY,
    company_id           uuid        NOT NULL REFERENCES companies (id),
    department_id        uuid        NOT NULL,
    month                date        NOT NULL,
    status               varchar(20) NOT NULL,
    version_number       int         NOT NULL CHECK (version_number >= 1),
    published_at         timestamptz,
    published_by         uuid REFERENCES users (id),
    published_violations jsonb,
    created_at           timestamptz NOT NULL,
    version              bigint      NOT NULL,
    CONSTRAINT ck_monthly_schedules_month CHECK (extract(DAY FROM month) = 1),
    CONSTRAINT ck_monthly_schedules_status CHECK (status IN ('DRAFT', 'PUBLISHED', 'SUPERSEDED')),
    CONSTRAINT ck_monthly_schedules_published CHECK (
        (status = 'DRAFT') = (published_at IS NULL) AND (published_at IS NULL) = (published_by IS NULL))
);

CREATE UNIQUE INDEX uq_monthly_schedules_current ON monthly_schedules (department_id, month)
    WHERE status <> 'SUPERSEDED';
CREATE INDEX ix_monthly_schedules_company ON monthly_schedules (company_id, month);

CREATE TABLE day_assignments (
    id            uuid PRIMARY KEY,
    company_id    uuid        NOT NULL REFERENCES companies (id),
    schedule_id   uuid        NOT NULL REFERENCES monthly_schedules (id) ON DELETE CASCADE,
    employee_id   uuid        NOT NULL,
    date          date        NOT NULL,
    kind          varchar(20) NOT NULL,
    shift_id      uuid REFERENCES shifts (id),
    break_start   timestamp,
    break_minutes int CHECK (break_minutes >= 0),
    CONSTRAINT uq_day_assignments UNIQUE (schedule_id, employee_id, date),
    CONSTRAINT ck_day_assignments_kind CHECK (
        kind IN ('UNSET', 'WORK', 'REST', 'HOLIDAY_OFF', 'VACATION', 'MEDICAL_LEAVE', 'OTHER_LEAVE')),
    CONSTRAINT ck_day_assignments_shift CHECK ((kind = 'WORK') = (shift_id IS NOT NULL))
);

CREATE INDEX ix_day_assignments_employee ON day_assignments (company_id, employee_id, date);

CREATE TABLE work_segments (
    day_assignment_id uuid      NOT NULL REFERENCES day_assignments (id) ON DELETE CASCADE,
    company_id        uuid      NOT NULL REFERENCES companies (id),
    position          int       NOT NULL CHECK (position >= 0),
    start_at          timestamp NOT NULL,
    end_at            timestamp NOT NULL,
    CONSTRAINT pk_work_segments PRIMARY KEY (day_assignment_id, position),
    CONSTRAINT ck_work_segments_period CHECK (end_at > start_at)
);

CREATE TABLE known_warnings (
    id         uuid PRIMARY KEY,
    company_id uuid         NOT NULL REFERENCES companies (id),
    rule_code  varchar(40)  NOT NULL,
    reason     varchar(500) NOT NULL CHECK (char_length(reason) >= 10),
    created_by uuid         NOT NULL REFERENCES users (id),
    created_at timestamptz  NOT NULL,
    revoked_by uuid REFERENCES users (id),
    revoked_at timestamptz,
    CONSTRAINT ck_known_warnings_revoked CHECK ((revoked_at IS NULL) = (revoked_by IS NULL))
);

CREATE INDEX ix_known_warnings_active ON known_warnings (company_id) WHERE revoked_at IS NULL;

CREATE TABLE known_warning_employees (
    known_warning_id uuid NOT NULL REFERENCES known_warnings (id) ON DELETE CASCADE,
    company_id       uuid NOT NULL REFERENCES companies (id),
    employee_id      uuid NOT NULL,
    CONSTRAINT pk_known_warning_employees PRIMARY KEY (known_warning_id, employee_id)
);

DO $$
DECLARE
    tenant_table text;
BEGIN
    FOREACH tenant_table IN ARRAY ARRAY['monthly_schedules', 'day_assignments', 'work_segments',
                                        'known_warnings', 'known_warning_employees']
    LOOP
        EXECUTE format('ALTER TABLE %I ENABLE ROW LEVEL SECURITY', tenant_table);
        EXECUTE format('ALTER TABLE %I FORCE ROW LEVEL SECURITY', tenant_table);
        EXECUTE format('CREATE POLICY %I ON %I USING (rls_bypassed() OR company_id = current_company_id()) '
                       || 'WITH CHECK (rls_bypassed() OR company_id = current_company_id())',
                       tenant_table || '_tenant_isolation', tenant_table);
    END LOOP;
END;
$$;
