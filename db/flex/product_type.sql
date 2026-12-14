--liquibase formatted sql
-- Manually managed file
-- noqa: disable=RF04

-- changeset flex:product-type-create runOnChange:false endDelimiter:--
--validCheckSum 9:18e48392eb1f925c51a26ae97dc35b4d
--validCheckSum 9:494d1fbb5cf105ee262d6409349feeba
CREATE TABLE IF NOT EXISTS product_type (
    id bigint PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    business_id text NOT NULL UNIQUE CHECK (
        char_length(business_id) <= 64
    ),
    name text NOT NULL,
    service text NOT NULL CHECK (
        char_length(service) <= 64
    ),
    products text NULL CHECK (
        char_length(products) <= 128
    ),
    product_group text NOT NULL CHECK (
        char_length(product_group) <= 64
    )
);

-- changeset flex:product-type-add-product-group runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'flex' AND table_name = 'product_type' AND column_name = 'product_group'
ALTER TABLE flex.product_type
ADD COLUMN IF NOT EXISTS product_group text NULL
CHECK (char_length(product_group) <= 64);

-- every product type is its own group, except the product types that were
-- added to an existing group
UPDATE flex.product_type
SET
    product_group = CASE business_id
        WHEN 'manual_frequency_restoration_disruption'
            THEN 'manual_frequency_restoration'
        ELSE business_id
    END
WHERE product_group IS NULL;

ALTER TABLE flex.product_type
ALTER COLUMN product_group SET NOT NULL;

-- changeset flex:product-type-rename-business-ids runOnChange:false endDelimiter:;
-- the reference data is loaded by business_id, so the renamed product types
-- would be inserted as new rows if they were not renamed before the load
UPDATE flex.product_type
SET business_id = 'automatic_frequency_containment_normal'
WHERE business_id = 'automatic_frequency_containment';

UPDATE flex.product_type
SET business_id = 'manual_frequency_restoration_disturbance'
WHERE business_id = 'manual_frequency_restoration_disruption';

-- changeset flex:product-type-ids-exists runOnChange:true endDelimiter:--
-- foreign key check but for an array
CREATE OR REPLACE FUNCTION product_type_ids_exists(
    product_type_ids bigint[]
)
RETURNS boolean
SECURITY DEFINER
LANGUAGE sql
AS $$
    SELECT NOT EXISTS (
        SELECT product_type_id FROM unnest(product_type_ids) product_type_id -- noqa
        WHERE NOT EXISTS (
                SELECT 1 FROM flex.product_type WHERE id = product_type_id
            )
    )
$$;
