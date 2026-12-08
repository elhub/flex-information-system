--liquibase formatted sql
-- Manually managed file

-- changeset flex:service-providing-group-status-inactive runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:3 SELECT COUNT(*) FROM (SELECT regexp_matches(conbin, '\[', 'g') FROM pg_catalog.pg_constraint WHERE conname = 'service_providing_group_status_check') bracket_occurrences
-- (NB: string constants are represented with an array of ASCII codes, if we
-- find 3 arrays it means the status enum has 3 values, which is a way to spot
-- that 'inactive' is missing)
ALTER TABLE flex.service_providing_group
DROP CONSTRAINT service_providing_group_status_check;

ALTER TABLE flex.service_providing_group
ADD CONSTRAINT service_providing_group_status_check CHECK (
    status IN (
        'new',
        'active',
        'inactive',
        'terminated'
    )
);

-- changeset flex:service-providing-group-add-bidding-zone-column runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'flex' AND table_name = 'service_providing_group' AND column_name = 'bidding_zone'
ALTER TABLE flex.service_providing_group
DISABLE TRIGGER USER;

ALTER TABLE flex.service_providing_group
ADD COLUMN bidding_zone text;

UPDATE flex.service_providing_group
SET bidding_zone = 'NO3'
WHERE bidding_zone IS NULL;

ALTER TABLE flex.service_providing_group_history
ADD COLUMN bidding_zone text;

UPDATE flex.service_providing_group_history
SET bidding_zone = 'NO3'
WHERE bidding_zone IS NULL;

ALTER TABLE flex.service_providing_group
ALTER COLUMN bidding_zone SET NOT NULL;

ALTER TABLE flex.service_providing_group
ENABLE TRIGGER USER;

-- changeset flex:check-service-providing-group-bidding-zone runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM pg_catalog.pg_constraint WHERE conname = 'check_service_providing_group_bidding_zone'
ALTER TABLE flex.service_providing_group
ADD CONSTRAINT check_service_providing_group_bidding_zone CHECK (
    bidding_zone IN ('NO1', 'NO2', 'NO3', 'NO4', 'NO5')
);

-- changeset flex:service-providing-group-additional-information-add runOnChange:false endDelimiter:--
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'flex' AND table_name = 'service_providing_group' AND column_name = 'additional_information'
ALTER TABLE flex.service_providing_group
ADD COLUMN IF NOT EXISTS additional_information text;
ALTER TABLE flex.service_providing_group_history
ADD COLUMN IF NOT EXISTS additional_information text;
--

-- changeset flex:service-providing-group-grid-prequalification-trigger-delete runOnChange:true endDelimiter:;
DROP TRIGGER IF EXISTS service_providing_group_activation
ON flex.service_providing_group;
DROP FUNCTION IF EXISTS service_providing_group_activation();
DROP FUNCTION IF EXISTS
add_spg_grid_prequalifications_for_future_impacted_system_operators(bigint);

-- changeset flex:service-providing-group-created-at runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'flex' AND table_name = 'service_providing_group' AND column_name = 'created_at'

ALTER TABLE flex.service_providing_group
ADD COLUMN IF NOT EXISTS created_at timestamp with time zone;

ALTER TABLE flex.service_providing_group_history
ADD COLUMN IF NOT EXISTS created_at timestamp with time zone;

SELECT public.disable_triggers();

-- must compute the field manually for existing records
-- (we pick the earliest record in history or main table)
UPDATE flex.service_providing_group AS spg
SET
    created_at = COALESCE(
        (
            SELECT MIN(LOWER(spgh.record_time_range))
            FROM flex.service_providing_group_history AS spgh
            WHERE spgh.id = spg.id
        ),
        LOWER(spg.record_time_range)
    )
WHERE created_at IS NULL;

UPDATE flex.service_providing_group_history AS h
SET created_at = spg.created_at
FROM flex.service_providing_group AS spg
WHERE h.id = spg.id
    AND h.created_at IS NULL;

SELECT public.enable_triggers();

ALTER TABLE flex.service_providing_group
ALTER COLUMN created_at SET DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE flex.service_providing_group
ALTER COLUMN created_at SET NOT NULL;

-- changeset flex:service-providing-group-add-business-id runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM information_schema.columns WHERE table_schema = 'flex' AND table_name = 'service_providing_group' AND column_name = 'business_id'
ALTER TABLE flex.service_providing_group
ADD COLUMN business_id text;

ALTER TABLE flex.service_providing_group
ADD COLUMN business_id_type text REFERENCES flex.business_id_type (name);

ALTER TABLE flex.service_providing_group_history
ADD COLUMN business_id text;

ALTER TABLE flex.service_providing_group_history
ADD COLUMN business_id_type text;

-- changeset flex:service-providing-group-check-business-id runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM pg_catalog.pg_constraint WHERE conname = 'check_service_providing_group_business_id'
ALTER TABLE flex.service_providing_group
ADD CONSTRAINT check_service_providing_group_business_id CHECK (
    business_id IS NULL
    OR VALIDATE_BUSINESS_ID(business_id, business_id_type)
);

-- changeset flex:service-providing-group-check-business-id-type runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM pg_catalog.pg_constraint WHERE conname = 'check_service_providing_group_business_id_type'
ALTER TABLE flex.service_providing_group
ADD CONSTRAINT check_service_providing_group_business_id_type CHECK (
    business_id_type IS NULL
    OR business_id_type IN ('nno_ro')
);

-- changeset flex:service-providing-group-unique-business-id runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM pg_catalog.pg_constraint WHERE conname = 'service_providing_group_business_id_key'
ALTER TABLE flex.service_providing_group
ADD CONSTRAINT service_providing_group_business_id_key UNIQUE (business_id);
