--liquibase formatted sql
-- Manually managed file

-- changeset flex:service-providing-group-product-application-create runOnChange:true endDelimiter:--
-- relation between SPG and SO with the product type
CREATE TABLE IF NOT EXISTS service_providing_group_product_application (
    id bigint PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    service_providing_group_id bigint NOT NULL,
    procuring_system_operator_id bigint NOT NULL,
    procuring_system_operator_party_type text GENERATED ALWAYS AS (
        'system_operator'
    ) STORED,
    product_type_ids bigint[] NOT NULL CHECK (
        product_type_ids_exists(product_type_ids)
    ),
    status text NOT NULL DEFAULT 'requested',
    -- the legacy fields are deprecated, the details are the source of truth
    maximum_active_power_up decimal(9, 3) NULL,
    maximum_active_power_down decimal(9, 3) NULL,
    additional_information text NULL,
    ramping_capability text NULL,
    ramping_description text NULL,
    application_details jsonb NULL,
    assessment_details jsonb NULL,
    prequalified_at timestamp with time zone NULL,
    verified_at timestamp with time zone NULL,
    created_at timestamp with time zone NOT NULL DEFAULT current_timestamp,
    complete_at timestamp with time zone NULL,
    prequalification_expires_at timestamp with time zone NULL,
    record_time_range tstzrange NOT NULL DEFAULT tstzrange(
        localtimestamp, null, '[)'
    ),
    recorded_by bigint NOT NULL DEFAULT current_identity(),

    CONSTRAINT spg_product_application_status_check CHECK (
        status IN (
            'requested',
            'prequalification',
            'temporary_qualified',
            'prequalified',
            'verified',
            'rejected',
            'inactive'
        )
    ),
    CONSTRAINT spg_product_application_maximum_active_power_required_check
    CHECK (
        application_details IS NOT null
        OR (
            maximum_active_power_up IS NOT null
            AND maximum_active_power_down IS NOT null
        )
    ),
    CONSTRAINT spg_product_application_details_object_check CHECK (
        coalesce(jsonb_typeof(application_details), 'object') = 'object'
        AND coalesce(jsonb_typeof(assessment_details), 'object') = 'object'
    ),
    CONSTRAINT spg_product_application_maximum_active_power_up_check CHECK (
        maximum_active_power_up >= 0
    ),
    CONSTRAINT spg_product_application_maximum_active_power_down_check CHECK (
        maximum_active_power_down >= 0
    ),
    CONSTRAINT spg_product_application_additional_information_check CHECK (
        char_length(additional_information) <= 512
    ),
    CONSTRAINT spg_product_application_ramping_capability_check CHECK (
        ramping_capability IN ('always', 'partial', 'never')
    ),
    CONSTRAINT service_providing_group_product_application_spg_fkey
    FOREIGN KEY (service_providing_group_id)
    REFERENCES service_providing_group (id),
    CONSTRAINT service_providing_group_product_application_system_operator_fkey
    FOREIGN KEY (
        procuring_system_operator_id, procuring_system_operator_party_type
    ) REFERENCES party (id, type)
);

-- changeset flex:service-providing-group-product-application-ready-for-market-function runOnChange:true endDelimiter:--
CREATE OR REPLACE FUNCTION spg_product_application_ready_for_market_check(
    spgpa record
)
RETURNS boolean
SECURITY INVOKER
IMMUTABLE
LANGUAGE plpgsql
AS
$$
BEGIN
    RETURN (
        spgpa.status != 'inactive'
        AND (
            spgpa.status IN ('prequalified', 'verified', 'temporary_qualified')
            OR spgpa.prequalified_at IS NOT null
            OR spgpa.verified_at IS NOT null
        )
    );
END;
$$;

-- changeset flex:service-providing-group-product-application-insert-on-active-spg-function runOnChange:true endDelimiter:--
-- trigger to check that the SPG is active before adding a product application
CREATE OR REPLACE FUNCTION
service_providing_group_product_application_insert_on_active_spg()
RETURNS trigger
SECURITY INVOKER
LANGUAGE plpgsql
AS
$$
BEGIN
    IF (
        SELECT status FROM service_providing_group
        WHERE id = NEW.service_providing_group_id
    ) <> 'active'
    THEN
        RAISE sqlstate 'PT400' using
            message = 'service providing group is not active';
        RETURN null;
    END IF;

    RETURN NEW;
END;
$$;

-- changeset flex:service-providing-group-product-application-insert-on-active-spg-trigger runOnChange:true endDelimiter:--
-- SPGPA-VAL001
CREATE OR REPLACE TRIGGER
service_providing_group_product_application_insert_on_active_spg
BEFORE INSERT ON service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION
service_providing_group_product_application_insert_on_active_spg();

-- changeset flex:service-providing-group-product-application-sp-status-update-function runOnChange:true endDelimiter:--
-- trigger to check that an update done by the SP is always done when requested,
-- or when moving between requested and inactive, or reset
-- (rejected->requested)
-- RLS: SPGPA-SP002
CREATE OR REPLACE FUNCTION
service_providing_group_product_application_sp_status_update()
RETURNS trigger
SECURITY INVOKER
LANGUAGE plpgsql
AS
$$
BEGIN
    IF NOT (
        (OLD.status = 'requested' AND NEW.status IN ('requested', 'inactive'))
        OR (OLD.status IN ('rejected', 'inactive') AND NEW.status = 'requested')
    ) THEN
        RAISE sqlstate 'PT400' using
            message =
                'A service provider can only update an application when its'
                || ' status is "requested", deactivate it by setting the'
                || ' status to "inactive", or reset it to "requested" after'
                || ' rejection or deactivation. Any other updates must be done'
                || ' by the system operator.';
        RETURN null;
    END IF;

    RETURN NEW;
END;
$$;

-- changeset flex:service-providing-group-product-application-sp-status-update-trigger runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER
service_providing_group_product_application_sp_status_update
BEFORE UPDATE ON service_providing_group_product_application
FOR EACH ROW
WHEN (current_role = 'flex_service_provider') -- noqa
EXECUTE FUNCTION
service_providing_group_product_application_sp_status_update();

-- changeset flex:service-providing-group-product-application-status-insert-trigger runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER
service_providing_group_product_application_status_insert
BEFORE INSERT ON service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION status.restrict_insert('requested');

-- changeset flex:service-providing-group-product-application-capture-event runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER service_providing_group_product_application_event
AFTER INSERT OR UPDATE ON service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION capture_event('service_providing_group');

-- changeset flex:service-providing-group-product-application-check-timestamp-on-status-update runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER spgpa_check_timestamp_on_status_prequalified
BEFORE UPDATE ON service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION utils.check_timestamp_on_status_update(
    'prequalified_at', 'status',
    '{prequalified}', -- SPGPA-VAL004
    '{rejected}'      -- SPGPA-VAL006
);

CREATE OR REPLACE TRIGGER spgpa_check_timestamp_on_status_verified
BEFORE UPDATE ON service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION utils.check_timestamp_on_status_update(
    'verified_at', 'status',
    '{verified}', -- SPGPA-VAL005
    '{rejected}'  -- SPGPA-VAL006
);

CREATE OR REPLACE TRIGGER spgpa_verify_timestamp_on_status_prequalification_expires_at
BEFORE UPDATE ON service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION utils.check_timestamp_on_status_update(
    'prequalification_expires_at', 'status',
    '{prequalified}', -- SPGPA-VAL004
    '{rejected}'      -- SPGPA-VAL006
);

-- changeset flex:service-providing-group-product-application-sync-grid-prequalifications-function runOnChange:true endDelimiter:--
CREATE OR REPLACE FUNCTION spgpa_sync_grid_prequalifications()
RETURNS trigger
SECURITY DEFINER
LANGUAGE plpgsql
AS
$$
BEGIN
    -- NB: one SPG-PA change triggers the general SPG-GP sync on all SPGs
    -- (this is intended: cheap to run and regularly ensures data consistency)
    PERFORM flex.service_providing_group_grid_prequalification_sync();
    RETURN NEW;
END;
$$;

-- changeset flex:service-providing-group-product-application-sync-grid-prequalifications-trigger runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER spgpa_sync_grid_prequalifications
AFTER UPDATE OF status ON flex.service_providing_group_product_application
FOR EACH ROW
WHEN (
    NEW.status IS DISTINCT FROM OLD.status -- noqa
    AND OLD.status = 'requested' AND NEW.status != 'rejected' -- noqa
)
EXECUTE FUNCTION spgpa_sync_grid_prequalifications();

-- changeset flex:service-providing-group-product-application-check-duplicates-function runOnChange:true endDelimiter:--
-- SPGPA-VAL010
CREATE OR REPLACE FUNCTION spgpa_check_duplicates()
RETURNS trigger
SECURITY DEFINER
LANGUAGE plpgsql
AS
$$
DECLARE
    already_applied_product_type_ids bigint [];
    applied_twice_product_type_ids bigint [];
    product_type_names text;
BEGIN
    -- on update, skip check if product types did not change
    IF (
        TG_OP = 'UPDATE'
        AND NEW.product_type_ids IS NOT DISTINCT FROM OLD.product_type_ids
    ) THEN
        RETURN NEW;
    END IF;

    -- product types with an existing application for the same SPG and SO
    SELECT array_agg(DISTINCT product_type_id)
    INTO already_applied_product_type_ids
    FROM (
        SELECT unnest(product_type_ids) AS product_type_id
        FROM flex.service_providing_group_product_application
        WHERE service_providing_group_id = NEW.service_providing_group_id
        AND procuring_system_operator_id = NEW.procuring_system_operator_id
        AND id <> NEW.id
    ) pt;

    -- product types in the current application that are in the previous set
    SELECT ARRAY(
        SELECT unnest(NEW.product_type_ids)
        INTERSECT
        SELECT unnest(already_applied_product_type_ids)
    )
    INTO applied_twice_product_type_ids;

    IF array_length(applied_twice_product_type_ids, 1) IS NOT null THEN
        SELECT array_to_string(array_agg(name), ', ')
        INTO product_type_names
        FROM flex.product_type
        WHERE id = ANY(applied_twice_product_type_ids);

        RAISE sqlstate 'PT400' using
            message =
                'Product type(s) '
                || product_type_names
                || ' have already been applied for on this service providing group and system operator. Please modify the existing application(s) instead.';
        RETURN null;
    END IF;

    RETURN NEW;
END;
$$;

-- changeset flex:service-providing-group-product-application-check-duplicates-trigger runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER spgpa_check_duplicates
BEFORE INSERT OR UPDATE
ON flex.service_providing_group_product_application
FOR EACH ROW
EXECUTE FUNCTION spgpa_check_duplicates();
