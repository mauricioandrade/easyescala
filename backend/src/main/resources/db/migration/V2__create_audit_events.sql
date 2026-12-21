CREATE TABLE audit_events (
    id            uuid PRIMARY KEY,
    company_id    uuid,
    actor_user_id uuid,
    type          varchar(80) NOT NULL,
    target_id     uuid,
    payload       jsonb       NOT NULL DEFAULT '{}'::jsonb,
    occurred_at   timestamptz NOT NULL
);

CREATE INDEX ix_audit_events_company_occurred ON audit_events (company_id, occurred_at DESC);

ALTER TABLE audit_events ENABLE ROW LEVEL SECURITY;
ALTER TABLE audit_events FORCE ROW LEVEL SECURITY;

CREATE POLICY audit_events_tenant_isolation ON audit_events
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

REVOKE UPDATE, DELETE ON audit_events FROM ${app-role};
