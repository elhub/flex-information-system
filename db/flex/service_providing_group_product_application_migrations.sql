--liquibase formatted sql
-- Manually managed file

-- changeset flex:service-providing-group-product-application-product-type-insert-function runOnChange:true endDelimiter:--
-- trigger to check that the upserted product types are active for the SO
CREATE OR REPLACE FUNCTION
service_providing_group_product_application_product_type_insert()
RETURNS trigger
SECURITY INVOKER
LANGUAGE plpgsql
AS
$$
DECLARE
    l_pt_id bigint;
BEGIN
    FOR l_pt_id IN SELECT unnest(NEW.product_type_ids) LOOP
        IF NOT EXISTS (
            SELECT 1 FROM system_operator_product_type
            WHERE system_operator_id = NEW.procuring_system_operator_id
            AND product_type_id = l_pt_id
            AND status = 'active'
        ) THEN
            RAISE sqlstate 'PT400' using
                message =
                    'product type ' || (
                        SELECT business_id FROM product_type
                        WHERE id = l_pt_id
                    ) || ' is not active for system operator';
            RETURN null;
        END IF;
    END LOOP;

    RETURN NEW;
END;
$$;

-- changeset flex:service-providing-group-product-application-product-type-insert-trigger runOnChange:true endDelimiter:--
-- SPGPA-VAL002
CREATE OR REPLACE TRIGGER
service_providing_group_product_application_product_type_insert
BEFORE INSERT OR UPDATE ON service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION
service_providing_group_product_application_product_type_insert();

-- changeset flex:service-providing-group-product-application-sp-qualified-insert-function runOnChange:true endDelimiter:--
-- trigger to check that the SP upserting the SPGPA is (being) qualified by the
-- SO for these product types
CREATE OR REPLACE FUNCTION
service_providing_group_product_application_sp_qualified_insert()
RETURNS trigger
SECURITY INVOKER
LANGUAGE plpgsql
AS
$$
DECLARE
    l_sp_id bigint;
    l_qualifying_pt_ids bigint[];
    l_pt_id bigint;
BEGIN
    SELECT service_provider_id INTO l_sp_id
    FROM service_providing_group
    WHERE id = NEW.service_providing_group_id;

    SELECT COALESCE(array_agg(qpt_id), '{}'::bigint[]) INTO l_qualifying_pt_ids
    FROM (
        SELECT DISTINCT unnest(product_type_ids) AS qpt_id
        FROM service_provider_product_application
        WHERE service_provider_id = l_sp_id
            AND system_operator_id = NEW.procuring_system_operator_id
            AND status != 'not_qualified'
    ) qpt_ids;

    FOR l_pt_id IN SELECT unnest(NEW.product_type_ids) LOOP
        IF l_pt_id NOT IN (SELECT unnest(l_qualifying_pt_ids)) THEN
            RAISE sqlstate 'PT400' using
                message =
                    'a service provider product application must be created for this product before sending a service providing group product application';
            RETURN null;
        END IF;
    END LOOP;

    RETURN NEW;
END;
$$;

-- changeset flex:service-providing-group-product-application-sp-qualified-insert-trigger runOnChange:true endDelimiter:--
-- SPGPA-VAL003
CREATE OR REPLACE TRIGGER
service_providing_group_product_application_sp_qualified_insert
BEFORE INSERT OR UPDATE ON service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION
service_providing_group_product_application_sp_qualified_insert();

-- changeset flex:spgpa-add-ramping-columns runOnChange:true endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'flex' AND table_name = 'service_providing_group_product_application' AND column_name = 'ramping_capability'
ALTER TABLE flex.service_providing_group_product_application
ADD COLUMN IF NOT EXISTS ramping_capability text NULL
CONSTRAINT spg_product_application_ramping_capability_check
CHECK (ramping_capability IN ('always', 'partial', 'never'));

ALTER TABLE flex.service_providing_group_product_application_history
ADD COLUMN IF NOT EXISTS ramping_capability text NULL;

ALTER TABLE flex.service_providing_group_product_application
ADD COLUMN IF NOT EXISTS ramping_description text NULL;

ALTER TABLE flex.service_providing_group_product_application_history
ADD COLUMN IF NOT EXISTS ramping_description text NULL;

UPDATE flex.service_providing_group_product_application
SET
    ramping_capability = 'always',
    ramping_description = 'default ramping description'
WHERE (
    ramping_capability IS NULL OR ramping_description IS NULL
) AND 1 = any(product_type_ids);

-- changeset flex:service-providing-group-product-application-ramping-capability-function runOnChange:true endDelimiter:--
-- SPGPA-VAL007
ALTER TABLE flex.service_providing_group_product_application
DROP CONSTRAINT IF EXISTS spg_product_application_ramping_capability_required_check;

CREATE OR REPLACE FUNCTION
spg_product_application_ramping_capability_required_check()
RETURNS trigger
SECURITY INVOKER
LANGUAGE plpgsql
AS
$$
BEGIN
    -- applications with details have the ramping in application_details
    IF NEW.application_details IS NULL
    AND NULLIF(NEW.ramping_capability, '') IS NULL AND EXISTS (
       SELECT 1
       FROM unnest(NEW.product_type_ids) AS pt_update_id
       JOIN flex.product_type pt ON pt.id = pt_update_id
       WHERE pt.business_id IN ('manual_frequency_restoration', 'manual_frequency_restoration_disturbance')
    ) THEN
        RAISE sqlstate 'PT400' using
            message = 'ramping_capability is required and must not be null';
    END IF;
RETURN NEW;
END;
$$;

-- changeset flex:service-providing-group-product-application-ramping-capability-trigger runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER
spg_product_application_ramping_capability_required_check
BEFORE INSERT OR UPDATE ON
service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION
spg_product_application_ramping_capability_required_check();


-- changeset flex:service-providing-group-product-application-ramping-description-function runOnChange:true endDelimiter:--
-- SPGPA-VAL008
ALTER TABLE flex.service_providing_group_product_application
DROP CONSTRAINT IF EXISTS spg_product_application_ramping_description_check;

CREATE OR REPLACE FUNCTION
spg_product_application_ramping_description_check()
RETURNS trigger
SECURITY INVOKER
LANGUAGE plpgsql
AS
$$
BEGIN
    -- applications with details have the ramping in application_details
    IF NEW.application_details IS NULL
    AND NULLIF(NEW.ramping_description, '') IS NULL AND EXISTS(
       SELECT 1
       FROM unnest(NEW.product_type_ids) AS pt_update_id
       JOIN flex.product_type pt ON pt.id = pt_update_id
       WHERE pt.business_id IN ('manual_frequency_restoration', 'manual_frequency_restoration_disturbance')
    ) THEN
       RAISE sqlstate 'PT400' using
           message = 'ramping_description is required and must not be empty';
   END IF;
RETURN NEW;
END;
$$;

-- changeset flex:service-providing-group-product-application-ramping-description-trigger runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER
spg_product_application_ramping_description_check
BEFORE INSERT OR UPDATE ON
flex.service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION
spg_product_application_ramping_description_check();

-- changeset flex:service-providing-group-product-application-product-type-ids-not-empty-function runOnChange:true endDelimiter:--
-- trigger to check that product_type_ids is not empty
CREATE OR REPLACE FUNCTION
service_providing_group_product_application_product_type_ids_not_empty()
RETURNS trigger
SECURITY INVOKER
LANGUAGE plpgsql
AS
$$
BEGIN
    IF array_length(NEW.product_type_ids, 1) IS NULL THEN
        RAISE sqlstate 'PT400' using
            message = 'product_type_ids must not be empty';
        RETURN null;
    END IF;

    RETURN NEW;
END;
$$;

-- changeset flex:service-providing-group-product-application-product-type-ids-not-empty-trigger runOnChange:true endDelimiter:--
-- SPGPA-VAL009
CREATE OR REPLACE TRIGGER
service_providing_group_product_application_product_type_ids_not_empty
BEFORE INSERT OR UPDATE ON
flex.service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION
service_providing_group_product_application_product_type_ids_not_empty();

-- changeset flex:spgpa-created-at-complete-at runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'flex' AND table_name = 'service_providing_group_product_application' AND column_name = 'created_at'

ALTER TABLE flex.service_providing_group_product_application
ADD COLUMN IF NOT EXISTS created_at timestamp with time zone;

ALTER TABLE flex.service_providing_group_product_application
ADD COLUMN IF NOT EXISTS complete_at timestamp with time zone;

ALTER TABLE flex.service_providing_group_product_application_history
ADD COLUMN IF NOT EXISTS created_at timestamp with time zone;

ALTER TABLE flex.service_providing_group_product_application_history
ADD COLUMN IF NOT EXISTS complete_at timestamp with time zone;

SELECT public.disable_triggers();

-- must compute the field manually for existing records
-- (we pick the earliest record in history or main table)
UPDATE flex.service_providing_group_product_application AS spgpa
SET
    created_at = coalesce(
        (
            SELECT min(lower(spgpah.record_time_range))
            FROM flex.service_providing_group_product_application_history AS spgpah
            WHERE spgpah.id = spgpa.id
        ),
        lower(spgpa.record_time_range)
    )
WHERE created_at IS NULL;

UPDATE flex.service_providing_group_product_application_history AS h
SET created_at = spgpa.created_at
FROM flex.service_providing_group_product_application AS spgpa
WHERE h.id = spgpa.id
    AND h.created_at IS NULL;

UPDATE flex.service_providing_group_product_application
SET complete_at = created_at -- initial best guess
WHERE status NOT IN ('requested', 'rejected') AND complete_at IS NULL;

UPDATE flex.service_providing_group_product_application_history
SET complete_at = created_at -- initial best guess
WHERE status NOT IN ('requested', 'rejected') AND complete_at IS NULL;

SELECT public.enable_triggers();

ALTER TABLE flex.service_providing_group_product_application
ALTER COLUMN created_at SET DEFAULT current_timestamp;

ALTER TABLE flex.service_providing_group_product_application
ALTER COLUMN created_at SET NOT NULL;


-- changeset flex:spgpa-check-timestamp-on-status-complete runOnChange:true endDelimiter:--
-- SPGPA-VAL011
CREATE OR REPLACE TRIGGER spgpa_check_timestamp_on_status_complete
BEFORE UPDATE ON flex.service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION utils.check_timestamp_on_status_update(
    'complete_at', 'status',
    '{prequalification,temporary_qualified,prequalified,verified}',
    '{}'
);
-- changeset flex:spgpa-add-inactive-status runOnChange:false endDelimiter:;
-- preconditions onFail:MARK_RAN
-- precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM pg_catalog.pg_constraint WHERE conname = 'spg_product_application_status_check' AND pg_get_constraintdef(oid) LIKE '%inactive%'
ALTER TABLE flex.service_providing_group_product_application
DROP CONSTRAINT IF EXISTS spg_product_application_status_check;
ALTER TABLE flex.service_providing_group_product_application
ADD CONSTRAINT spg_product_application_status_check
CHECK (
    status IN (
        'requested',
        'prequalification',
        'temporary_qualified',
        'prequalified',
        'verified',
        'rejected',
        'inactive'
    )
);

-- changeset flex:spgpa-add-new-column-requested-at runOnChange:false endDelimiter:;
ALTER TABLE flex.service_providing_group_product_application
ADD COLUMN IF NOT EXISTS requested_at timestamp with time zone;

-- changeset flex:spgpa-add-new-column-requested-at-history-table runOnChange:false endDelimiter:;
ALTER TABLE flex.service_providing_group_product_application_history
ADD COLUMN IF NOT EXISTS requested_at timestamp with time zone;

-- changeset flex:spgpa-requested-at-new-insert-func runOnChange:true endDelimiter:--
CREATE OR REPLACE FUNCTION flex.spgpa_set_requested_at()
RETURNS trigger
SECURITY INVOKER
LANGUAGE plpgsql
AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        -- FISO/PSO keep a supplied value; everyone else (and no value) gets now
        IF current_role IN ('flex_flexibility_information_system_operator',
                            'flex_system_operator') THEN
            NEW.requested_at := coalesce(NEW.requested_at, current_timestamp);
        ELSE
            NEW.requested_at := current_timestamp;
        END IF;

    ELSIF NEW.requested_at IS DISTINCT FROM OLD.requested_at THEN
        -- manual edit: only FISO/PSO, and their value wins even on a move into requested
        IF current_role NOT IN ('flex_flexibility_information_system_operator',
                                'flex_system_operator') THEN
            RAISE sqlstate 'PT403' USING
                message = 'Only FISO or PSO can edit requested_at';
        END IF;

    ELSIF NEW.status = 'requested'
        AND OLD.status IS DISTINCT FROM 'requested' THEN
        -- moved into requested (rejected/inactive -> requested) with no manual value: reset
        NEW.requested_at := current_timestamp;
    END IF;

    RETURN NEW;
END;
$$;

-- changeset flex:spgpa-set-requested-at-on-insert runOnChange:false endDelimiter:;
CREATE OR REPLACE TRIGGER service_providing_group_product_application_set_requested_at
BEFORE INSERT OR UPDATE ON flex.service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION flex.spgpa_set_requested_at();

-- changeset flex:spgpa-add-prequalification-expires-at runOnChange:false endDelimiter:;
ALTER TABLE flex.service_providing_group_product_application
ADD COLUMN IF NOT EXISTS prequalification_expires_at timestamp with time zone;

ALTER TABLE flex.service_providing_group_product_application_history
ADD COLUMN IF NOT EXISTS prequalification_expires_at timestamp with time zone;


-- changeset flex:spgpa-backfill-prequalification-expires-at runOnChange:false endDelimiter:;
SELECT public.disable_triggers();
UPDATE flex.service_providing_group_product_application
SET prequalification_expires_at = prequalified_at + interval '5 years'
WHERE status = 'prequalified'
    AND prequalification_expires_at IS NULL;


UPDATE flex.service_providing_group_product_application_history
SET prequalification_expires_at = prequalified_at + interval '5 years'
WHERE status IN ('prequalified') AND prequalification_expires_at IS NULL;

SELECT public.enable_triggers();


-- changeset flex:spgpa-check-timestamp-on-status-prequalification-expires-at runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER spgpa_verify_timestamp_on_status_prequalification_expires_at
BEFORE UPDATE ON flex.service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION utils.check_timestamp_on_status_update(
    'prequalification_expires_at', 'status',
    '{prequalified}', -- SPGPA-VAL004
    '{rejected}'      -- SPGPA-VAL006
);

-- changeset flex:spgpa-add-details-columns runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'flex' AND table_name = 'service_providing_group_product_application' AND column_name = 'application_details'
ALTER TABLE flex.service_providing_group_product_application
ADD COLUMN IF NOT EXISTS application_details jsonb NULL,
ADD COLUMN IF NOT EXISTS assessment_details jsonb NULL;

ALTER TABLE flex.service_providing_group_product_application_history
ADD COLUMN IF NOT EXISTS application_details jsonb NULL,
ADD COLUMN IF NOT EXISTS assessment_details jsonb NULL;

-- the maximum active power moves into the application details; it is still
-- required as long as the application has no details
ALTER TABLE flex.service_providing_group_product_application
ALTER COLUMN maximum_active_power_up DROP NOT NULL,
ALTER COLUMN maximum_active_power_down DROP NOT NULL;

ALTER TABLE flex.service_providing_group_product_application_history
ALTER COLUMN maximum_active_power_up DROP NOT NULL,
ALTER COLUMN maximum_active_power_down DROP NOT NULL;

ALTER TABLE flex.service_providing_group_product_application
ADD CONSTRAINT spg_product_application_maximum_active_power_required_check
CHECK (
    application_details IS NOT NULL
    OR (
        maximum_active_power_up IS NOT NULL
        AND maximum_active_power_down IS NOT NULL
    )
);

ALTER TABLE flex.service_providing_group_product_application
ADD CONSTRAINT spg_product_application_details_object_check
CHECK (
    coalesce(jsonb_typeof(application_details), 'object') = 'object'
    AND coalesce(jsonb_typeof(assessment_details), 'object') = 'object'
);

-- changeset flex:spgpa-backfill-application-details runOnChange:false endDelimiter:;
-- mFRR applications get their legacy fields as application details
SELECT public.disable_triggers();

UPDATE flex.service_providing_group_product_application AS spgpa
SET
    application_details = jsonb_strip_nulls(jsonb_build_object(
        'additional_information', spgpa.additional_information,
        'manual_frequency_restoration', jsonb_build_object(
            'manual_frequency_restoration', jsonb_build_object(
                'maximum_active_power_up', spgpa.maximum_active_power_up,
                'maximum_active_power_down', spgpa.maximum_active_power_down,
                'ramping_capability', spgpa.ramping_capability,
                'ramping_description', spgpa.ramping_description
            )
        )
    ))
FROM flex.product_type AS pt
WHERE spgpa.product_type_ids = ARRAY[pt.id]
    AND pt.business_id = 'manual_frequency_restoration'
    AND spgpa.application_details IS NULL
    AND spgpa.maximum_active_power_up IS NOT NULL
    AND spgpa.maximum_active_power_down IS NOT NULL
    AND nullif(spgpa.ramping_capability, '') IS NOT NULL
    AND nullif(spgpa.ramping_description, '') IS NOT NULL;

UPDATE flex.service_providing_group_product_application_history AS spgpah
SET
    application_details = jsonb_strip_nulls(jsonb_build_object(
        'additional_information', spgpah.additional_information,
        'manual_frequency_restoration', jsonb_build_object(
            'manual_frequency_restoration', jsonb_build_object(
                'maximum_active_power_up', spgpah.maximum_active_power_up,
                'maximum_active_power_down', spgpah.maximum_active_power_down,
                'ramping_capability', spgpah.ramping_capability,
                'ramping_description', spgpah.ramping_description
            )
        )
    ))
FROM flex.product_type AS pt
WHERE spgpah.product_type_ids = ARRAY[pt.id]
    AND pt.business_id = 'manual_frequency_restoration'
    AND spgpah.application_details IS NULL
    AND spgpah.maximum_active_power_up IS NOT NULL
    AND spgpah.maximum_active_power_down IS NOT NULL
    AND nullif(spgpah.ramping_capability, '') IS NOT NULL
    AND nullif(spgpah.ramping_description, '') IS NOT NULL;

SELECT public.enable_triggers();

-- changeset flex:spgpa-backfill-application-details-report runOnChange:false endDelimiter:--
-- what the backfill did not cover stays as it is
DO $$
DECLARE
    l_not_backfilled bigint;
BEGIN
    SELECT count(*) INTO l_not_backfilled
    FROM flex.service_providing_group_product_application
    WHERE application_details IS NULL
        AND (
            maximum_active_power_up IS NOT NULL
            OR maximum_active_power_down IS NOT NULL
            OR ramping_capability IS NOT NULL
            OR ramping_description IS NOT NULL
            OR additional_information IS NOT NULL
        );
    RAISE NOTICE 'SPGPA without application details but with legacy values: %',
        l_not_backfilled;
END
$$;
