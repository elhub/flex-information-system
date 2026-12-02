set client_min_messages to warning;
create extension if not exists pgtap;

-- lets verify that pgtap works
begin;
select plan(1);

select ok(
    now() = now(), -- noqa: ST10
    'now() = now() should return true'
);
select finish();
rollback;

-- load our functions
create schema if not exists flex;
\i /db/flex/business_id_type.sql
