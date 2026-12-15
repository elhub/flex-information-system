--liquibase formatted sql
-- utils for generating synthetic test data identifiers
-- see docs/guides/test-data.md

-- changeset flex:test-data-birth-date runOnChange:true endDelimiter:--
-- Birth date of test user N: N days after 1990-12-31
CREATE OR REPLACE FUNCTION test_data.birth_date(in_user_id bigint)
RETURNS date
AS $$
    SELECT (DATE '1990-12-31' + in_user_id::integer);
$$ LANGUAGE sql IMMUTABLE;

-- changeset flex:test-data-ssn runOnChange:true endDelimiter:--
-- Social security number of test user N: birth date (DDMMYY) + zero-padded N
CREATE OR REPLACE FUNCTION test_data.ssn(in_user_id bigint)
RETURNS text
AS $$
    SELECT to_char(test_data.birth_date(in_user_id), 'DDMMYY')
        || lpad(in_user_id::text, 5, '0');
$$ LANGUAGE sql IMMUTABLE;

-- changeset flex:test-data-email runOnChange:true endDelimiter:--
-- Email of a test user: first.last@flex.test in lowercase
CREATE OR REPLACE FUNCTION test_data.email(
    in_first_name text,
    in_last_name text
)
RETURNS text
AS $$
    SELECT lower(in_first_name) || '.' || lower(in_last_name) || '@flex.test';
$$ LANGUAGE sql IMMUTABLE;

-- changeset flex:test-data-org-number runOnChange:true endDelimiter:--
-- Organisation number: 9 + 4 digits N + 4 digits increment
CREATE OR REPLACE FUNCTION test_data.org_number(
    in_user_id bigint,
    in_increment bigint
)
RETURNS text
AS $$
    SELECT '9' || lpad(in_user_id::text, 4, '0')
        || lpad(in_increment::text, 4, '0');
$$ LANGUAGE sql IMMUTABLE;

-- changeset flex:test-data-gln runOnChange:true endDelimiter:--
-- GLN: 7081 + 4 digits N + 4 digits increment + check digit
CREATE OR REPLACE FUNCTION test_data.gln(
    in_user_id bigint,
    in_increment bigint
)
RETURNS text
AS $$
    SELECT gs1.add_check_digit(
        '7081' || lpad(in_user_id::text, 4, '0')
        || lpad(in_increment::text, 4, '0')
    );
$$ LANGUAGE sql IMMUTABLE;

-- changeset flex:test-data-eic-y runOnChange:true endDelimiter:--
-- EIC-Y: 50Y-00- + 4 digits N + 4 digits increment + check character.
-- When the check character is a hyphen, which is not valid, the 00 part is
-- incremented until a valid check character is found.
CREATE OR REPLACE FUNCTION test_data.eic_y(
    in_user_id bigint,
    in_increment bigint
)
RETURNS text
AS $$
DECLARE
  l_eic text;
  l_part bigint := 0;
BEGIN
  LOOP
    l_eic := eic.add_check_char(
      '50Y-' || lpad(l_part::text, 2, '0') || '-'
      || lpad(in_user_id::text, 4, '0') || lpad(in_increment::text, 4, '0')
    );
    EXIT WHEN right(l_eic, 1) <> '-';
    l_part := l_part + 1;
  END LOOP;

  RETURN l_eic;
END;
$$ LANGUAGE plpgsql IMMUTABLE;

-- changeset flex:test-data-gsrn runOnChange:true endDelimiter:--
-- GSRN: 70705 + 4 digits N + 4 digits MGA increment + 4 digits increment
-- + check digit
CREATE OR REPLACE FUNCTION test_data.gsrn(
    in_user_id bigint,
    in_mga_increment bigint,
    in_increment bigint
)
RETURNS text
AS $$
    SELECT gs1.add_check_digit(
        '70705' || lpad(in_user_id::text, 4, '0')
        || lpad(in_mga_increment::text, 4, '0')
        || lpad(in_increment::text, 4, '0')
    );
$$ LANGUAGE sql IMMUTABLE;

-- changeset flex:test-data-gsrn-seq runOnChange:true endDelimiter:--
-- GSRN in a separate series from test_data.gsrn, for accounting points
-- numbered by a sequence: 70706 + 4 digits N + 8 digits increment
-- + check digit
CREATE OR REPLACE FUNCTION test_data.gsrn_seq(
    in_user_id bigint,
    in_increment bigint
)
RETURNS text
AS $$
    SELECT gs1.add_check_digit(
        '70706' || lpad(in_user_id::text, 4, '0')
        || lpad(in_increment::text, 8, '0')
    );
$$ LANGUAGE sql IMMUTABLE;
