--liquibase formatted sql
-- accounting point test data
-- see docs/guides/test-data.md

-- changeset flex:test-data-accounting-point runOnChange:true endDelimiter:--
-- Add a single accounting point to a metering grid area, with an energy
-- supplier and an end user. Returns null, and leaves everything untouched, if
-- an accounting point with the business id already exists.
CREATE OR REPLACE FUNCTION test_data.accounting_point(
    in_business_id text,
    in_metering_grid_area_id bigint,
    in_energy_supplier_id bigint,
    in_end_user_id bigint
)
RETURNS bigint
AS $$
DECLARE
  l_accounting_point_id bigint;
BEGIN
  INSERT INTO flex.accounting_point (business_id, location)
  VALUES (
    in_business_id,
    ST_GeomFromEWKT('SRID=4326;POINT(5.3234103 60.3972037)')
  )
  ON CONFLICT (business_id) DO NOTHING
  RETURNING id INTO l_accounting_point_id;

  IF l_accounting_point_id IS NULL THEN
    RETURN null;
  END IF;

  INSERT INTO flex.accounting_point_metering_grid_area (
    accounting_point_id, metering_grid_area_id, valid_time_range
  )
  VALUES (
    l_accounting_point_id, in_metering_grid_area_id,
    tstzrange('2023-05-01 00:00:00 Europe/Oslo', null, '[)')
  );

  INSERT INTO flex.accounting_point_energy_supplier (
    accounting_point_id, energy_supplier_id, valid_time_range
  )
  VALUES (
    l_accounting_point_id, in_energy_supplier_id,
    tstzrange('2023-05-01 00:00:00 Europe/Oslo', null, '[)')
  );

  INSERT INTO flex.accounting_point_end_user (
    accounting_point_id, end_user_id, valid_time_range
  )
  VALUES (
    l_accounting_point_id, in_end_user_id,
    tstzrange('2023-05-01 00:00:00 Europe/Oslo', null, '[)')
  );

  RETURN l_accounting_point_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-accounting-points runOnChange:true endDelimiter:--
-- Add accounting points to a metering grid area. Odd increments get the first
-- energy supplier and end user, even increments get the second. Accounting
-- points that already exist are left untouched.
CREATE OR REPLACE FUNCTION test_data.accounting_points(
    in_user_id bigint,
    in_mga_increment bigint,
    in_metering_grid_area_id bigint,
    in_count bigint,
    in_energy_supplier_ids bigint[],
    in_end_user_ids bigint[]
)
RETURNS void
AS $$
DECLARE
  l_increment bigint;
  l_index integer;
BEGIN
  FOR l_increment IN 1..in_count LOOP
    l_index := ((l_increment - 1) % 2) + 1;

    PERFORM test_data.accounting_point(
      test_data.gsrn(in_user_id, in_mga_increment, l_increment),
      in_metering_grid_area_id,
      in_energy_supplier_ids[l_index],
      in_end_user_ids[l_index]
    );
  END LOOP;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-accounting-point-seq runOnChange:true endDelimiter:--
-- Gives out unique increments for accounting points that are not part of the
-- fixed numbering of an account's metering grid areas, see test_data.gsrn_seq
CREATE SEQUENCE IF NOT EXISTS test_data.accounting_point_seq;
