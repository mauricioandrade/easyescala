GRANT USAGE ON SCHEMA public TO ${app-role};

ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO ${app-role};

ALTER DEFAULT PRIVILEGES IN SCHEMA public
    GRANT USAGE, SELECT ON SEQUENCES TO ${app-role};

CREATE FUNCTION current_company_id() RETURNS uuid
    LANGUAGE sql STABLE
AS $$ SELECT nullif(current_setting('app.company_id', true), '')::uuid $$;

CREATE FUNCTION rls_bypassed() RETURNS boolean
    LANGUAGE sql STABLE
AS $$ SELECT coalesce(current_setting('app.bypass_rls', true), 'off') = 'on' $$;

GRANT EXECUTE ON FUNCTION current_company_id() TO ${app-role};
GRANT EXECUTE ON FUNCTION rls_bypassed() TO ${app-role};
