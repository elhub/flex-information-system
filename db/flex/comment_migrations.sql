--liquibase formatted sql
-- Manually managed file

-- changeset flex:comment-content-max-length-10000 runOnChange:false endDelimiter:--
-- Raise the limit of the content of the comments from 2048 to 10000 characters.
-- The comment tables are created with CREATE TABLE IF NOT EXISTS, so changing
-- the limit in the generated table definitions does not affect existing
-- databases.
-- The CHECK constraint is unnamed in the table definition, and Postgres
-- truncates the generated name for long table names. Therefore, the constraint
-- is looked up as the CHECK constraint on the content column instead of by
-- name, and then recreated with the same name.
-- The history tables are created with LIKE without INCLUDING CONSTRAINTS, so
-- they have no length constraint and need no change.
DO
$$
DECLARE
    l_constraint record;
BEGIN
    FOR l_constraint IN
        SELECT
            c.conrelid::regclass AS table_name,
            c.conname AS constraint_name
        FROM pg_catalog.pg_constraint AS c
        INNER JOIN pg_catalog.pg_attribute AS a
            ON c.conrelid = a.attrelid
            AND a.attname = 'content'
        WHERE
            c.contype = 'c'
            -- constraint on the content column only
            AND c.conkey = ARRAY[a.attnum]
            AND c.conrelid IN (
                'flex.controllable_unit_suspension_comment'::regclass,
                'flex.service_provider_product_application_comment'::regclass,
                'flex.service_provider_product_suspension_comment'::regclass,
                'flex.service_providing_group_grid_prequalification_comment'::regclass,
                'flex.service_providing_group_grid_suspension_comment'::regclass,
                'flex.service_providing_group_product_application_comment'::regclass,
                'flex.service_providing_group_product_suspension_comment'::regclass
            )
    LOOP
        EXECUTE format(
            'ALTER TABLE %s DROP CONSTRAINT %I',
            l_constraint.table_name, l_constraint.constraint_name
        );
        EXECUTE format(
            'ALTER TABLE %s ADD CONSTRAINT %I CHECK (char_length(content) <= 10000)',
            l_constraint.table_name, l_constraint.constraint_name
        );
    END LOOP;
END;
$$;
