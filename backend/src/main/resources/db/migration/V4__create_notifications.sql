CREATE TABLE notifications (
    id         uuid PRIMARY KEY,
    company_id uuid         NOT NULL REFERENCES companies (id),
    user_id    uuid         NOT NULL,
    type       varchar(60)  NOT NULL,
    title      varchar(150) NOT NULL,
    body       text         NOT NULL,
    created_at timestamptz  NOT NULL,
    read_at    timestamptz
);

CREATE INDEX ix_notifications_user_unread ON notifications (user_id, read_at, created_at DESC);

ALTER TABLE notifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE notifications FORCE ROW LEVEL SECURITY;
CREATE POLICY notifications_tenant_isolation ON notifications
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());
