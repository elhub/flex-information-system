--liquibase formatted sql
-- metering grid area test data
-- see docs/guides/test-data.md

-- changeset flex:test-data-metering-grid-area runOnChange:true endDelimiter:--
-- Add a metering grid area operated by a system operator, in the price area
-- given by the increment (NO1-5, starting from 1). The area with the same
-- business id is reused.
CREATE OR REPLACE FUNCTION test_data.metering_grid_area(
    in_user_id bigint,
    in_increment bigint,
    in_name text,
    in_system_operator_id bigint
)
RETURNS bigint
AS $$
DECLARE
  l_mga_id bigint;
BEGIN
  INSERT INTO flex.metering_grid_area (business_id, name)
  VALUES (test_data.eic_y(in_user_id, in_increment), in_name)
  ON CONFLICT (business_id) DO NOTHING
  RETURNING id INTO l_mga_id;

  IF l_mga_id IS NULL THEN
    SELECT mga.id INTO l_mga_id FROM flex.metering_grid_area mga
    WHERE mga.business_id = test_data.eic_y(in_user_id, in_increment);
    RETURN l_mga_id;
  END IF;

  INSERT INTO flex.metering_grid_area_system_operator (
    metering_grid_area_id, system_operator_id, valid_time_range
  )
  VALUES (
    l_mga_id, in_system_operator_id,
    tstzrange('2023-05-01 00:00:00 Europe/Oslo', null, '[)')
  );

  INSERT INTO flex.metering_grid_area_price_area (
    metering_grid_area_id, price_area, valid_time_range
  )
  VALUES (
    l_mga_id, 'NO' || ((in_increment - 1) % 5 + 1),
    tstzrange('2023-05-01 00:00:00 Europe/Oslo', null, '[)')
  );

  RETURN l_mga_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-balance-responsibility runOnChange:true endDelimiter:--
-- Make a BRP responsible for the balance of an energy supplier in a metering
-- grid area, for both energy directions
CREATE OR REPLACE FUNCTION test_data.balance_responsibility(
    in_metering_grid_area_id bigint,
    in_energy_supplier_id bigint,
    in_balance_responsible_party_id bigint
)
RETURNS void
AS $$
BEGIN
  INSERT INTO flex.energy_supplier_balance_responsibility (
    metering_grid_area_id, energy_supplier_id, balance_responsible_party_id,
    energy_direction, valid_time_range
  )
  SELECT
    in_metering_grid_area_id, in_energy_supplier_id,
    in_balance_responsible_party_id, d.energy_direction,
    tstzrange('2023-05-01 00:00:00 Europe/Oslo', null, '[)')
  FROM (VALUES ('consumption'), ('production')) AS d (energy_direction)
  WHERE NOT EXISTS (
    SELECT 1 FROM flex.energy_supplier_balance_responsibility esbr
    WHERE esbr.metering_grid_area_id = in_metering_grid_area_id
      AND esbr.energy_supplier_id = in_energy_supplier_id
      AND esbr.energy_direction = d.energy_direction
  );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;
