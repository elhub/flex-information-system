--liquibase formatted sql
-- Manually managed file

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
