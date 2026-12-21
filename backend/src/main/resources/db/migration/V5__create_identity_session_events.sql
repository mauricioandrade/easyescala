CREATE TABLE users (
    id                    uuid PRIMARY KEY,
    email                 varchar(254) NOT NULL,
    name                  varchar(150) NOT NULL,
    password_hash         varchar(100),
    platform_admin        boolean      NOT NULL DEFAULT false,
    status                varchar(20)  NOT NULL CHECK (status IN ('ACTIVE', 'DISABLED')),
    failed_login_attempts int          NOT NULL DEFAULT 0,
    locked_until          timestamptz,
    password_changed_at   timestamptz,
    created_at            timestamptz  NOT NULL,
    version               bigint       NOT NULL DEFAULT 0
);

CREATE UNIQUE INDEX uq_users_email ON users (lower(email));

CREATE TABLE memberships (
    id             uuid PRIMARY KEY,
    company_id     uuid        NOT NULL REFERENCES companies (id),
    user_id        uuid        NOT NULL REFERENCES users (id),
    role           varchar(20) NOT NULL CHECK (role IN ('COMPANY_ADMIN', 'MANAGER', 'EMPLOYEE')),
    status         varchar(20) NOT NULL CHECK (status IN ('ACTIVE', 'INACTIVE')),
    created_at     timestamptz NOT NULL,
    deactivated_at timestamptz,
    deactivated_by uuid REFERENCES users (id),
    CONSTRAINT uq_memberships_company_user UNIQUE (company_id, user_id)
);

CREATE INDEX ix_memberships_user ON memberships (user_id);

CREATE TABLE invitations (
    id               uuid PRIMARY KEY,
    company_id       uuid         NOT NULL REFERENCES companies (id),
    email            varchar(254) NOT NULL,
    name             varchar(150) NOT NULL,
    role             varchar(20)  NOT NULL CHECK (role IN ('COMPANY_ADMIN', 'MANAGER', 'EMPLOYEE')),
    status           varchar(20)  NOT NULL CHECK (status IN ('PENDING', 'ACCEPTED', 'EXPIRED', 'REVOKED')),
    token_hash       varchar(64),
    token_expires_at timestamptz,
    invited_by       uuid REFERENCES users (id),
    accepted_user_id uuid REFERENCES users (id),
    created_at       timestamptz  NOT NULL,
    updated_at       timestamptz  NOT NULL,
    CONSTRAINT uq_invitations_token UNIQUE (token_hash)
);

CREATE INDEX ix_invitations_company ON invitations (company_id);
CREATE UNIQUE INDEX uq_invitations_pending_email ON invitations (company_id, lower(email)) WHERE status = 'PENDING';

CREATE TABLE password_reset_tokens (
    id         uuid PRIMARY KEY,
    user_id    uuid        NOT NULL REFERENCES users (id),
    token_hash varchar(64) NOT NULL,
    expires_at timestamptz NOT NULL,
    used_at    timestamptz,
    created_at timestamptz NOT NULL,
    CONSTRAINT uq_password_reset_tokens_token UNIQUE (token_hash)
);

CREATE INDEX ix_password_reset_tokens_user ON password_reset_tokens (user_id);

CREATE TABLE terms_acceptances (
    id              uuid PRIMARY KEY,
    user_id         uuid        NOT NULL REFERENCES users (id),
    terms_version   varchar(20) NOT NULL,
    privacy_version varchar(20) NOT NULL,
    accepted_at     timestamptz NOT NULL
);

CREATE INDEX ix_terms_acceptances_user ON terms_acceptances (user_id);

ALTER TABLE notifications ADD CONSTRAINT fk_notifications_user FOREIGN KEY (user_id) REFERENCES users (id);

ALTER TABLE memberships ENABLE ROW LEVEL SECURITY;
ALTER TABLE memberships FORCE ROW LEVEL SECURITY;
CREATE POLICY memberships_tenant_isolation ON memberships
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

ALTER TABLE invitations ENABLE ROW LEVEL SECURITY;
ALTER TABLE invitations FORCE ROW LEVEL SECURITY;
CREATE POLICY invitations_tenant_isolation ON invitations
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

-- Spring Session JDBC 4.2 official PostgreSQL schema
CREATE TABLE spring_session (
    primary_id            char(36) NOT NULL,
    session_id            char(36) NOT NULL,
    creation_time         bigint   NOT NULL,
    last_access_time      bigint   NOT NULL,
    max_inactive_interval int      NOT NULL,
    expiry_time           bigint   NOT NULL,
    principal_name        varchar(100),
    CONSTRAINT spring_session_pk PRIMARY KEY (primary_id)
);

CREATE UNIQUE INDEX spring_session_ix1 ON spring_session (session_id);
CREATE INDEX spring_session_ix2 ON spring_session (expiry_time);
CREATE INDEX spring_session_ix3 ON spring_session (principal_name);

CREATE TABLE spring_session_attributes (
    session_primary_id char(36)     NOT NULL,
    attribute_name     varchar(200) NOT NULL,
    attribute_bytes    bytea        NOT NULL,
    CONSTRAINT spring_session_attributes_pk PRIMARY KEY (session_primary_id, attribute_name),
    CONSTRAINT spring_session_attributes_fk FOREIGN KEY (session_primary_id)
        REFERENCES spring_session (primary_id) ON DELETE CASCADE
);

-- Spring Modulith 2.2 JDBC event publication registry (schema v2, PostgreSQL)
CREATE TABLE event_publication (
    id                     uuid                     NOT NULL,
    listener_id            text                     NOT NULL,
    event_type             text                     NOT NULL,
    serialized_event       text                     NOT NULL,
    publication_date       timestamp with time zone NOT NULL,
    completion_date        timestamp with time zone,
    status                 text,
    completion_attempts    int,
    last_resubmission_date timestamp with time zone,
    PRIMARY KEY (id)
);

CREATE INDEX event_publication_serialized_event_hash_idx ON event_publication USING hash (serialized_event);
CREATE INDEX event_publication_by_completion_date_idx ON event_publication (completion_date);
