SET client_min_messages TO notice;
SET search_path TO flex, public;

BEGIN;
SELECT plan(11);

SELECT ok(validate_business_id('NOKG00776', 'nno_ro'), 'valid NNO RO');
SELECT ok(validate_business_id('NOPT10000', 'nno_ro'), 'another valid NNO RO');
SELECT ok(NOT validate_business_id('ABCD12345', 'nno_ro'), 'must start with NO');
SELECT ok(NOT validate_business_id(NULL, 'nno_ro'), 'NULL is invalid');
SELECT ok(NOT validate_business_id('', 'nno_ro'), 'empty string is invalid');
SELECT ok(NOT validate_business_id('NOK00776', 'nno_ro'), 'only 3 letters');
SELECT ok(NOT validate_business_id('NOKGH0776', 'nno_ro'), '5 letters, 4 digits');
SELECT ok(NOT validate_business_id('NOKG0077', 'nno_ro'), 'only 4 digits');
SELECT ok(NOT validate_business_id('NOKG007766', 'nno_ro'), 'too many digits');
SELECT ok(NOT validate_business_id('nokg00776', 'nno_ro'), 'lowercase letters');
SELECT ok(NOT validate_business_id('NOKG00 76', 'nno_ro'), 'non-digit in number');

SELECT finish();

ROLLBACK;
