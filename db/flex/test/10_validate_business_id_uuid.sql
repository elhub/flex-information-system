SET client_min_messages TO notice;
SET search_path TO flex, public;

BEGIN;
SELECT plan(7);

SELECT ok(
    validate_business_id('00112233-4455-3677-8899-aabbccddeeff', 'uuid'),
    'valid UUID v3'
);
SELECT ok(
    validate_business_id('00112233-4455-4677-8899-aabbccddeeff', 'uuid'),
    'valid UUID v4'
);
SELECT ok(
    validate_business_id('2ed6657d-e927-568b-95e1-2665a8aea6a2', 'uuid'),
    'valid UUID v5'
);
SELECT ok(
    validate_business_id('00112233-4455-7677-8899-aabbccddeeff', 'uuid'),
    'valid UUID v7'
);
SELECT ok(
    NOT validate_business_id('00112233-4455-6677-8899-aabbccddeeff', 'uuid'),
    'unsupported UUID version'
);
SELECT ok(
    NOT validate_business_id(NULL, 'uuid'),
    'NULL is invalid'
);
SELECT ok(
    NOT validate_business_id('', 'uuid'),
    'empty string is invalid'
);

SELECT finish();

ROLLBACK;
