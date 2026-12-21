CREATE TABLE subscriptions (
    id                   uuid PRIMARY KEY,
    company_id           uuid        NOT NULL REFERENCES companies (id),
    plan                 varchar(50) NOT NULL,
    max_active_employees int         NOT NULL CHECK (max_active_employees > 0),
    status               varchar(20) NOT NULL CHECK (status IN ('TRIAL', 'ACTIVE', 'PAST_DUE', 'SUSPENDED', 'CANCELLED')),
    trial_ends_on        date,
    notes                text,
    updated_at           timestamptz NOT NULL,
    version              bigint      NOT NULL DEFAULT 0,
    CONSTRAINT uq_subscriptions_company UNIQUE (company_id)
);

CREATE TABLE subscription_history (
    id         uuid PRIMARY KEY,
    company_id uuid        NOT NULL REFERENCES companies (id),
    changed_by uuid REFERENCES users (id),
    changed_at timestamptz NOT NULL,
    changes    jsonb       NOT NULL,
    note       text        NOT NULL
);

CREATE INDEX ix_subscription_history_company_changed ON subscription_history (company_id, changed_at DESC);

CREATE TABLE trial_notifications (
    company_id uuid        NOT NULL REFERENCES companies (id),
    milestone  varchar(10) NOT NULL CHECK (milestone IN ('D7', 'D1')),
    sent_at    timestamptz NOT NULL,
    PRIMARY KEY (company_id, milestone)
);

ALTER TABLE subscriptions ENABLE ROW LEVEL SECURITY;
ALTER TABLE subscriptions FORCE ROW LEVEL SECURITY;
CREATE POLICY subscriptions_tenant_isolation ON subscriptions
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

ALTER TABLE subscription_history ENABLE ROW LEVEL SECURITY;
ALTER TABLE subscription_history FORCE ROW LEVEL SECURITY;
CREATE POLICY subscription_history_tenant_isolation ON subscription_history
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

ALTER TABLE trial_notifications ENABLE ROW LEVEL SECURITY;
ALTER TABLE trial_notifications FORCE ROW LEVEL SECURITY;
CREATE POLICY trial_notifications_tenant_isolation ON trial_notifications
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

REVOKE UPDATE, DELETE ON subscription_history FROM ${app-role};
