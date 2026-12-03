-- noqa: disable=all

BEGIN;
SELECT plan(4);

SELECT has_table('auth', 'session', 'auth.session exists');
SELECT has_table('auth', 'token', 'auth.token exists');

-- how our migration set up pg_partman, which does the partitioning itself
SELECT results_eq(
    $$SELECT partition_interval, premake, retention, retention_keep_table
      FROM partman.part_config WHERE parent_table = 'auth.token'$$,
    $$VALUES ('1 day'::text, 7, '1 day'::text, false)$$,
    'the token table has daily partitions made 7 days ahead, and dropped when a day old'
);

SELECT throws_ok(
    $$INSERT INTO auth.session (id, entity_id, expires_at)
OVERRIDING SYSTEM VALUE
      VALUES (1001, 1, now() + interval '1 hour');
      INSERT INTO auth.token (token_hash, session_id, expires_at)
      VALUES ('\x00', 1001, now() + interval '1 hour')$$,
    '23514',
    NULL,
    'a token hash must be 32 bytes'
);

SELECT finish();
ROLLBACK;
