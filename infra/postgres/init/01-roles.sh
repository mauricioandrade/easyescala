#!/bin/bash
set -euo pipefail

psql -v ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname "$POSTGRES_DB" \
  -v owner_user="$DB_OWNER_USER" -v owner_password="$DB_OWNER_PASSWORD" \
  -v app_user="$DB_APP_USER" -v app_password="$DB_APP_PASSWORD" -v db_name="$POSTGRES_DB" <<'SQL'
CREATE ROLE :"owner_user" LOGIN NOSUPERUSER NOCREATEROLE NOCREATEDB PASSWORD :'owner_password';
CREATE ROLE :"app_user" LOGIN NOSUPERUSER NOCREATEROLE NOCREATEDB NOBYPASSRLS PASSWORD :'app_password';
ALTER DATABASE :"db_name" OWNER TO :"owner_user";
ALTER SCHEMA public OWNER TO :"owner_user";
REVOKE ALL ON SCHEMA public FROM PUBLIC;
GRANT CONNECT ON DATABASE :"db_name" TO :"app_user";
SQL
