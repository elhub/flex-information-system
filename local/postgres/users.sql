BEGIN;

SELECT test_data.account(1, 'Felles', 'Felles', true);
SELECT test_data.account(2, 'Test', 'Suite', true);
SELECT test_data.account(3, 'Emil', 'Post', false);

SELECT set_config('flex.current_identity', '0', true);

-- Set keys for the generated SO and SP clients, keeping their assigned UUIDs.
WITH
    seed_client_keys (user_id, public_key) AS (
        VALUES
            (1, :'common_public_key'), (2, :'test_public_key'), (3, :'test_public_key')
    )

UPDATE flex.entity_client AS ec
SET public_key = seed_client_keys.public_key, recorded_by = 0
FROM seed_client_keys
    CROSS JOIN generate_series(1, 5) AS increments (gln_increment)
    INNER JOIN flex.party AS p
        ON p.business_id
            = test_data.gln(seed_client_keys.user_id, increments.gln_increment)
WHERE ec.party_id = p.id
    AND ec.entity_id = p.entity_id
    AND ec.name = p.name || ' Client'
    AND ec.public_key IS DISTINCT FROM seed_client_keys.public_key;

COMMIT;
