CREATE TABLE employees (
    id                      uuid PRIMARY KEY,
    company_id              uuid         NOT NULL REFERENCES companies (id),
    name                    varchar(150) NOT NULL,
    cpf                     varchar(11)  NOT NULL CHECK (cpf ~ '^[0-9]{11}$'),
    email                   varchar(254),
    job_title               varchar(100) NOT NULL,
    weekly_contract_minutes int          NOT NULL CHECK (weekly_contract_minutes > 0 AND weekly_contract_minutes <= 10080),
    unhealthy               boolean      NOT NULL DEFAULT false,
    hypersufficient         boolean      NOT NULL DEFAULT false,
    user_id                 uuid REFERENCES users (id),
    created_at              timestamptz  NOT NULL,
    updated_at              timestamptz  NOT NULL,
    version                 bigint       NOT NULL DEFAULT 0,
    CONSTRAINT uq_employees_cpf UNIQUE (company_id, cpf)
);

CREATE UNIQUE INDEX uq_employees_user ON employees (company_id, user_id) WHERE user_id IS NOT NULL;
CREATE INDEX ix_employees_name ON employees (company_id, lower(name));
CREATE INDEX ix_employees_email ON employees (company_id, lower(email));

CREATE TABLE employments (
    id             uuid PRIMARY KEY,
    company_id     uuid        NOT NULL REFERENCES companies (id),
    employee_id    uuid        NOT NULL REFERENCES employees (id),
    admission_date date        NOT NULL,
    dismissal_date date,
    admitted_by    uuid REFERENCES users (id),
    admitted_at    timestamptz NOT NULL,
    dismissed_by   uuid REFERENCES users (id),
    dismissed_at   timestamptz,
    CONSTRAINT ck_employments_period CHECK (dismissal_date IS NULL OR dismissal_date >= admission_date)
);

CREATE UNIQUE INDEX uq_employments_open ON employments (employee_id) WHERE dismissal_date IS NULL;
CREATE INDEX ix_employments_employee ON employments (employee_id, admission_date);
CREATE INDEX ix_employments_admission ON employments (company_id, admission_date);
CREATE INDEX ix_employments_dismissal ON employments (company_id, dismissal_date);

CREATE TABLE department_assignments (
    id            uuid PRIMARY KEY,
    company_id    uuid        NOT NULL REFERENCES companies (id),
    employee_id   uuid        NOT NULL REFERENCES employees (id),
    department_id uuid        NOT NULL REFERENCES departments (id),
    start_date    date        NOT NULL,
    created_by    uuid REFERENCES users (id),
    created_at    timestamptz NOT NULL,
    cancelled_at  timestamptz,
    cancelled_by  uuid REFERENCES users (id)
);

CREATE INDEX ix_department_assignments_employee ON department_assignments (employee_id, start_date)
    WHERE cancelled_at IS NULL;
CREATE INDEX ix_department_assignments_department ON department_assignments (company_id, department_id);

ALTER TABLE employees ENABLE ROW LEVEL SECURITY;
ALTER TABLE employees FORCE ROW LEVEL SECURITY;
CREATE POLICY employees_tenant_isolation ON employees
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

ALTER TABLE employments ENABLE ROW LEVEL SECURITY;
ALTER TABLE employments FORCE ROW LEVEL SECURITY;
CREATE POLICY employments_tenant_isolation ON employments
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

ALTER TABLE department_assignments ENABLE ROW LEVEL SECURITY;
ALTER TABLE department_assignments FORCE ROW LEVEL SECURITY;
CREATE POLICY department_assignments_tenant_isolation ON department_assignments
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

REVOKE DELETE ON employees, employments, department_assignments FROM ${app-role};
