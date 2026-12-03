-- NOTE: Init scripts only runs on first start of the container
-- It will NOT run on restarts
CREATE EXTENSION IF NOT EXISTS postgis;
CREATE EXTENSION IF NOT EXISTS pgcrypto;
CREATE EXTENSION IF NOT EXISTS "uuid-ossp"; -- noqa: RF05
CREATE EXTENSION IF NOT EXISTS btree_gist;
CREATE EXTENSION IF NOT EXISTS ltree;
CREATE EXTENSION IF NOT EXISTS pg_cron;
CREATE SCHEMA IF NOT EXISTS partman;
CREATE EXTENSION IF NOT EXISTS pg_partman SCHEMA partman;

-- flex is the main role for the application
CREATE ROLE flex WITH NOINHERIT LOGIN PASSWORD 'flex_password';
-- it owns all the schemas and objects in the database
-- it should be allowed to create new schemas
GRANT CREATE ON DATABASE flex TO flex;
-- also manage replication slots
ALTER USER flex WITH REPLICATION;

-- to allow the flex user to disable triggers during migrations,
-- we must grant it the ability to set the session_replication_role parameter
-- we do this via a security definer function since granting a user the privilege to
-- directly set it requires superuser privileges which is uncommon in cloud managed databases.
CREATE OR REPLACE FUNCTION public.disable_triggers()
RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
BEGIN
    SET LOCAL session_replication_role = 'replica';
END;
$$;

CREATE OR REPLACE FUNCTION public.enable_triggers()
RETURNS void
LANGUAGE plpgsql
SECURITY DEFINER
AS $$
BEGIN
    SET LOCAL session_replication_role = DEFAULT;
END;
$$;

GRANT EXECUTE ON FUNCTION public.disable_triggers() TO flex;
GRANT EXECUTE ON FUNCTION public.enable_triggers() TO flex;

-- the main schema must exist for liquibase to add its changelog tables
CREATE SCHEMA flex AUTHORIZATION flex;
-- grant cron job execution to flex
GRANT USAGE ON SCHEMA cron TO flex;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA cron TO flex;
-- grant partition management to flex, which owns the partitioned tables
GRANT ALL ON SCHEMA partman TO flex;
GRANT ALL ON ALL TABLES IN SCHEMA partman TO flex;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA partman TO flex;
GRANT EXECUTE ON ALL PROCEDURES IN SCHEMA partman TO flex;

-- authenticator is used by backend/postgREST to connect to the database
CREATE ROLE flex_authenticator
WITH NOINHERIT LOGIN PASSWORD 'authenticator_password';

-- party roles
CREATE ROLE flex_anonymous WITH NOINHERIT NOLOGIN;
CREATE ROLE flex_balance_responsible_party WITH NOLOGIN;
CREATE ROLE flex_common WITH NOLOGIN;
CREATE ROLE flex_end_user WITH NOLOGIN;
CREATE ROLE flex_energy_supplier WITH NOLOGIN;
CREATE ROLE flex_entity WITH NOLOGIN;
CREATE ROLE flex_flexibility_information_system_operator WITH NOLOGIN;
CREATE ROLE flex_market_operator WITH NOLOGIN;
CREATE ROLE flex_organisation WITH NOLOGIN;
CREATE ROLE flex_service_provider WITH NOLOGIN;
CREATE ROLE flex_system_operator WITH NOLOGIN;
CREATE ROLE flex_third_party WITH NOLOGIN;

-- sync roles
CREATE ROLE flex_staging_structure_data
WITH NOINHERIT LOGIN PASSWORD 'staging_structure_data_password';

-- flex_internal is similar to flex_anonymous but is used for internal
-- system roles. All internal roles are granted to flex_internal
-- and inherit from it. This way, we can easily add new internal roles
-- without having to add them all-over-the-place.
CREATE ROLE flex_internal WITH NOINHERIT NOLOGIN;

-- flex_operation_* roles are used for personal access to live
-- databases - for debug and error correction purposes.
CREATE ROLE flex_operation_readonly WITH NOINHERIT NOLOGIN BYPASSRLS;
CREATE ROLE flex_operation_update WITH NOINHERIT NOLOGIN BYPASSRLS;
CREATE ROLE flex_operation_readwrite WITH NOINHERIT NOLOGIN BYPASSRLS;

-- local_operator is the username of the user that
-- can be used to test operator privs on local
CREATE ROLE local_operator WITH LOGIN NOINHERIT PASSWORD '1234';
GRANT flex_operation_readonly TO local_operator;
GRANT flex_operation_update TO local_operator;
GRANT flex_operation_readwrite TO local_operator;

-- allow operators to read cron tables
GRANT USAGE ON SCHEMA cron TO
flex_operation_readonly,
flex_operation_update,
flex_operation_readwrite;
GRANT SELECT ON ALL TABLES IN SCHEMA cron TO flex_operation_readonly,
flex_operation_update,
flex_operation_readwrite;

-- internal roles
CREATE ROLE flex_internal_event_notification WITH NOLOGIN;
CREATE ROLE flex_internal_data WITH NOLOGIN;
CREATE ROLE flex_internal_auth WITH NOLOGIN;
GRANT flex_internal TO
flex_internal_event_notification,
flex_internal_data,
flex_internal_auth;

-- authenticator will set role to any of the party and internal roles
GRANT flex_anonymous TO flex_authenticator;
GRANT flex_balance_responsible_party TO flex_authenticator;
GRANT flex_end_user TO flex_authenticator;
GRANT flex_energy_supplier TO flex_authenticator;
GRANT flex_entity TO flex_authenticator;
GRANT flex_flexibility_information_system_operator TO flex_authenticator;
GRANT flex_market_operator TO flex_authenticator;
GRANT flex_organisation TO flex_authenticator;
GRANT flex_system_operator TO flex_authenticator;
GRANT flex_service_provider TO flex_authenticator;
GRANT flex_third_party TO flex_authenticator;

-- internal system roles
GRANT flex_internal_event_notification TO flex_authenticator;
GRANT flex_internal_data TO flex_authenticator;
GRANT flex_internal_auth TO flex_authenticator;

-- common and anonymous inherits from common
GRANT flex_anonymous TO
flex_balance_responsible_party,
flex_end_user,
flex_energy_supplier,
flex_entity,
flex_flexibility_information_system_operator,
flex_market_operator,
flex_organisation,
flex_system_operator,
flex_service_provider,
flex_third_party;

GRANT flex_common TO
flex_balance_responsible_party,
flex_end_user,
flex_energy_supplier,
flex_flexibility_information_system_operator,
flex_market_operator,
flex_organisation,
flex_system_operator,
flex_service_provider,
flex_third_party;

-- Monitoring
CREATE ROLE postgres_exporter
WITH NOINHERIT LOGIN PASSWORD 'postgres_exporter_password';
GRANT pg_monitor TO postgres_exporter;
GRANT pg_read_all_stats TO postgres_exporter;
-- https://github.com/prometheus-community/postgres_exporter/issues/1100
GRANT EXECUTE ON FUNCTION pg_catalog.pg_ls_waldir() TO postgres_exporter;
