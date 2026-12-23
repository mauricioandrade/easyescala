CREATE TABLE manager_scopes (
    membership_id uuid        NOT NULL REFERENCES memberships (id),
    department_id uuid        NOT NULL REFERENCES departments (id),
    company_id    uuid        NOT NULL REFERENCES companies (id),
    created_at    timestamptz NOT NULL,
    created_by    uuid REFERENCES users (id),
    CONSTRAINT pk_manager_scopes PRIMARY KEY (membership_id, department_id)
);

CREATE INDEX ix_manager_scopes_department ON manager_scopes (department_id);

ALTER TABLE manager_scopes ENABLE ROW LEVEL SECURITY;
ALTER TABLE manager_scopes FORCE ROW LEVEL SECURITY;
CREATE POLICY manager_scopes_tenant_isolation ON manager_scopes
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

ALTER TABLE invitations
    ADD COLUMN employee_id    uuid,
    ADD COLUMN department_ids uuid[] NOT NULL DEFAULT '{}';

CREATE UNIQUE INDEX uq_invitations_pending_employee ON invitations (company_id, employee_id)
    WHERE status = 'PENDING' AND employee_id IS NOT NULL;
