--liquibase formatted sql
-- Manually managed file

-- changeset flex:service-providing-group-create runOnChange:true endDelimiter:--
CREATE TABLE IF NOT EXISTS service_providing_group (
    id bigint PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    business_id text UNIQUE,
    business_id_type text REFERENCES business_id_type (name),
    name text NOT NULL, -- noqa
    service_provider_id bigint NOT NULL,
    service_provider_party_type text GENERATED ALWAYS AS (
        'service_provider'
    ) STORED,
    bidding_zone text NOT NULL,
    status text NOT NULL DEFAULT 'new' CHECK (
        status IN (
            'new',
            'active',
            'inactive',
            'terminated'
        )
    ),
    additional_information text,
    created_at timestamp with time zone NOT NULL DEFAULT current_timestamp,
    record_time_range tstzrange NOT NULL DEFAULT tstzrange(
        localtimestamp, null, '[)'
    ),
    recorded_by bigint NOT NULL DEFAULT current_identity(),
    CONSTRAINT check_service_providing_group_business_id CHECK (
        business_id IS null
        OR validate_business_id(business_id, business_id_type)
    ),
    CONSTRAINT check_service_providing_group_business_id_type CHECK (
        business_id_type IS null
        OR business_id_type IN ('nno_ro')
    ),
    CONSTRAINT fk_service_providing_group_service_provider_id FOREIGN KEY (
        service_provider_id, service_provider_party_type
    ) REFERENCES party (id, type),
    CONSTRAINT check_service_providing_group_bidding_zone CHECK (
        bidding_zone IN ('NO1', 'NO2', 'NO3', 'NO4', 'NO5')
    ),
    CONSTRAINT check_service_providing_group_name_length CHECK (
        (char_length(name) <= 128)
    )
);

-- changeset flex:service-providing-group-status-insert-trigger runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER service_providing_group_status_insert
BEFORE INSERT ON service_providing_group
FOR EACH ROW
EXECUTE FUNCTION status.restrict_insert('new');

-- changeset flex:service-providing-group-status-update-trigger runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER service_providing_group_status_update
BEFORE UPDATE OF status ON service_providing_group
FOR EACH ROW
WHEN (OLD.status IS DISTINCT FROM NEW.status) -- noqa
EXECUTE FUNCTION status.restrict_update('new');

-- changeset flex:service-providing-group-capture-event runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER service_providing_group_event
AFTER INSERT OR UPDATE ON service_providing_group
FOR EACH ROW
EXECUTE FUNCTION capture_event();

-- changeset flex:service-providing-group-activation-not-empty-function runOnChange:true endDelimiter:--
-- SPG-VAL001
CREATE OR REPLACE FUNCTION service_providing_group_activation_not_empty()
RETURNS trigger
SECURITY DEFINER
LANGUAGE plpgsql
AS
$$
DECLARE
    system_operator_id bigint;
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM flex.service_providing_group_membership spgm
        WHERE spgm.service_providing_group_id = NEW.id
        AND spgm.valid_time_range @> current_timestamp
    ) THEN
        RAISE sqlstate 'PT400' using
            message = 'empty service providing group cannot be activated';
        RETURN null;
    END IF;

    RETURN NEW;
END;
$$;

-- changeset flex:service-providing-group-activation-not-empty-trigger runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER service_providing_group_activation_not_empty
BEFORE UPDATE OF status ON service_providing_group
FOR EACH ROW
WHEN (OLD.status != 'active' AND NEW.status = 'active') -- noqa
EXECUTE FUNCTION service_providing_group_activation_not_empty();
