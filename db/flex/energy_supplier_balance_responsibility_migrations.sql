--liquibase formatted sql
-- Manually managed file

-- changeset flex:esbr-valid-time-overlap-deferrable runOnChange:false endDelimiter:;
--preconditions onFail:MARK_RAN
--precondition-sql-check expectedResult:0 SELECT COUNT(*) FROM pg_catalog.pg_constraint WHERE conname = 'energy_supplier_balance_responsibility_valid_time_overlap' AND condeferrable
ALTER TABLE flex.energy_supplier_balance_responsibility
DROP CONSTRAINT energy_supplier_balance_responsibility_valid_time_overlap;

ALTER TABLE flex.energy_supplier_balance_responsibility
ADD CONSTRAINT energy_supplier_balance_responsibility_valid_time_overlap
EXCLUDE USING gist (
    metering_grid_area_id WITH =,
    energy_supplier_id WITH =,
    energy_direction WITH =,
    valid_time_range WITH &&
) WHERE (valid_time_range IS NOT null)
DEFERRABLE INITIALLY IMMEDIATE;
