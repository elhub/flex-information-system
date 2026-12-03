--liquibase formatted sql

-- changeset flex:auth-session-table runOnChange:false endDelimiter:--
-- created at login, deleted at logout or on reuse or after expiration
-- deleting a session deletes its tokens
CREATE TABLE IF NOT EXISTS auth.session (
    id bigint PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    entity_id bigint NOT NULL REFERENCES flex.entity (id) ON DELETE CASCADE,
    expires_at timestamptz NOT NULL
);

-- changeset flex:auth-token-table runOnChange:false endDelimiter:--
-- created at login or on refresh, cleared partition by partition or on logout
CREATE TABLE IF NOT EXISTS auth.token (
    token_hash bytea NOT NULL,
    session_id bigint NOT NULL REFERENCES auth.session (id) ON DELETE CASCADE,
    expires_at timestamptz NOT NULL,
    used_at timestamptz NULL,

    PRIMARY KEY (token_hash, expires_at),
    CONSTRAINT check_token_hash_length CHECK (length(token_hash) = 32)
) PARTITION BY RANGE (expires_at);

-- changeset flex:auth-token-session-id-index runOnChange:false endDelimiter:--
CREATE INDEX IF NOT EXISTS token_session_id_idx ON auth.token (session_id);

-- changeset flex:auth-token-partitions runOnChange:false endDelimiter:--
-- make sure the daily partitions of the token table are created 7 days ahead
DO $$
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM partman.part_config WHERE parent_table = 'auth.token'
    ) THEN
        PERFORM partman.create_parent(
            p_parent_table := 'auth.token',
            p_control := 'expires_at',
            p_interval := '1 day',
            p_premake := 7,
            p_start_partition := to_char(now(), 'YYYY-MM-DD'),
            p_jobmon := false
        );
    END IF;
END
$$;

-- changeset flex:auth-token-partitions-config runOnChange:true endDelimiter:;
-- partitions are dropped when more than a day in the past
UPDATE partman.part_config
SET
    premake = 7,
    infinite_time_partitions = true,
    retention = '1 day',
    retention_keep_table = false
WHERE parent_table = 'auth.token';

-- changeset flex:auth-session-table-grant runOnChange:true endDelimiter:;
REVOKE ALL ON auth.session FROM public;
REVOKE ALL ON auth.token FROM public;
GRANT SELECT, INSERT, UPDATE, DELETE ON auth.session TO flex_internal_auth;
GRANT SELECT, INSERT, UPDATE, DELETE ON auth.token TO flex_internal_auth;
-- the default partition only has to be read, to monitor that it stays empty
REVOKE ALL ON auth.token_default FROM public;
GRANT SELECT ON auth.token_default TO flex_internal_auth;

-- changeset flex:auth-session-maintenance runOnChange:true endDelimiter:--
CREATE OR REPLACE FUNCTION auth.session_maintenance()
RETURNS void
LANGUAGE plpgsql
AS $$
BEGIN
    -- partition creation/deletion handled by pg_partman
    PERFORM partman.run_maintenance(
        p_parent_table := 'auth.token',
        p_jobmon := false
    );

    -- delete old sessions (tokens already gone with the dropped partitions)
    DELETE FROM auth.session
    WHERE expires_at < current_timestamp - interval '2 days';
END;
$$;

-- changeset flex:auth-session-maintenance-grant runOnChange:true endDelimiter:;
REVOKE EXECUTE ON FUNCTION auth.session_maintenance() FROM public;
GRANT EXECUTE ON FUNCTION auth.session_maintenance() TO flex_internal_auth;

-- changeset flex:auth-session-maintenance-job runOnChange:true endDelimiter:;
SELECT cron.schedule(
    'auth-session-maintenance',
    '16 21 * * *', -- once every day
    $$SELECT auth.session_maintenance()$$
);
