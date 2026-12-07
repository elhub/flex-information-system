--liquibase formatted sql
-- Manually managed file

-- changeset flex:area-create runOnChange:true endDelimiter:--
CREATE TABLE IF NOT EXISTS area (
    id bigint PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    name text NOT NULL, -- noqa
    business_id text NOT NULL UNIQUE,
    type text, -- noqa
    record_time_range tstzrange NOT NULL DEFAULT tstzrange(
        localtimestamp, null, '[)'
    ),
    recorded_by bigint NOT NULL DEFAULT current_identity(),

    CONSTRAINT area_business_id_check CHECK (
        validate_business_id(business_id, 'uuid')
    )
);
