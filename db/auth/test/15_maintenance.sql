-- noqa: disable=all

-- the partitions are created and dropped by pg_partman, which we do not test here

BEGIN;
SELECT plan(4);

-- an old session that must be deleted
INSERT INTO auth.session (id, entity_id, expires_at)
OVERRIDING SYSTEM VALUE
VALUES (1016, 1, now() - interval '3 days');

-- a current session that must survive
INSERT INTO auth.session (id, entity_id, expires_at)
OVERRIDING SYSTEM VALUE
VALUES (1017, 1, now() + interval '1 hour');
INSERT INTO auth.token (token_hash, session_id, expires_at)
VALUES (sha256('new'), 1017, now() + interval '1 hour');

SELECT lives_ok('SELECT auth.session_maintenance()', 'maintenance runs');

SELECT is(
    (SELECT count(*)::int FROM auth.session WHERE id = 1016),
    0,
    'the old session is deleted'
);
SELECT is(
    (SELECT count(*)::int FROM auth.session WHERE id = 1017),
    1,
    'the current session is kept'
);
SELECT is(
    (SELECT count(*)::int FROM auth.token WHERE session_id = 1017),
    1,
    'the current token is kept'
);

SELECT finish();
ROLLBACK;
