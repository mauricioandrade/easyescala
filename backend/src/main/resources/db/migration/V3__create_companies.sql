CREATE TABLE companies (
    id         uuid PRIMARY KEY,
    cnpj       varchar(14)  NOT NULL,
    legal_name varchar(150) NOT NULL,
    trade_name varchar(150),
    state      varchar(2)   NOT NULL CHECK (state ~ '^[A-Z]{2}$'),
    city       varchar(120) NOT NULL,
    created_at timestamptz  NOT NULL,
    version    bigint       NOT NULL DEFAULT 0,
    CONSTRAINT uq_companies_cnpj UNIQUE (cnpj)
);

CREATE TABLE establishments (
    id         uuid PRIMARY KEY,
    company_id uuid         NOT NULL REFERENCES companies (id),
    name       varchar(120) NOT NULL,
    is_default boolean      NOT NULL DEFAULT false,
    created_at timestamptz  NOT NULL
);

CREATE INDEX ix_establishments_company ON establishments (company_id);
CREATE UNIQUE INDEX uq_establishments_default ON establishments (company_id) WHERE is_default;

CREATE TABLE departments (
    id               uuid PRIMARY KEY,
    company_id       uuid         NOT NULL REFERENCES companies (id),
    establishment_id uuid         NOT NULL REFERENCES establishments (id),
    name             varchar(120) NOT NULL,
    is_default       boolean      NOT NULL DEFAULT false,
    created_at       timestamptz  NOT NULL
);

CREATE INDEX ix_departments_company ON departments (company_id);
CREATE UNIQUE INDEX uq_departments_default ON departments (establishment_id) WHERE is_default;

ALTER TABLE companies ENABLE ROW LEVEL SECURITY;
ALTER TABLE companies FORCE ROW LEVEL SECURITY;
CREATE POLICY companies_tenant_isolation ON companies
    USING (rls_bypassed() OR id = current_company_id())
    WITH CHECK (rls_bypassed() OR id = current_company_id());

ALTER TABLE establishments ENABLE ROW LEVEL SECURITY;
ALTER TABLE establishments FORCE ROW LEVEL SECURITY;
CREATE POLICY establishments_tenant_isolation ON establishments
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());

ALTER TABLE departments ENABLE ROW LEVEL SECURITY;
ALTER TABLE departments FORCE ROW LEVEL SECURITY;
CREATE POLICY departments_tenant_isolation ON departments
    USING (rls_bypassed() OR company_id = current_company_id())
    WITH CHECK (rls_bypassed() OR company_id = current_company_id());
