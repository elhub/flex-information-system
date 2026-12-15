BEGIN;

SELECT test_data.account(1, 'Felles', 'Felles', true);
SELECT test_data.account(2, 'Test', 'Suite', true);
SELECT test_data.account(3, 'Emil', 'Post', false);

COMMIT;
