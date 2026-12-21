--liquibase formatted sql
-- controllable unit test data
-- see docs/guides/test-data.md

-- changeset flex:test-data-technical-resource runOnChange:true endDelimiter:--
-- Add a technical resource to a controllable unit
CREATE OR REPLACE FUNCTION test_data.technical_resource(
    in_name text,
    in_controllable_unit_id bigint,
    in_technology text,
    in_maximum_active_power decimal DEFAULT 5.0
)
RETURNS bigint
AS $$
DECLARE
  l_technology_name text;
  l_id bigint;
BEGIN
  SELECT t.name INTO l_technology_name
  FROM flex.technology t WHERE t.id = in_technology;

  INSERT INTO flex.technical_resource (
    name, controllable_unit_id, technology, maximum_active_power,
    device_type, make, model
  )
  VALUES (
    in_name, in_controllable_unit_id, ARRAY[in_technology],
    in_maximum_active_power, 'other', 'ACME', l_technology_name || ' 2000'
  )
  RETURNING id INTO l_id;

  RETURN l_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-controllable-unit runOnChange:true endDelimiter:--
-- Add an active controllable unit on an accounting point, with a service
-- provider contract and three technical resources of the given technology.
-- The end user of the contract is the current end user of the accounting point.
CREATE OR REPLACE FUNCTION test_data.controllable_unit(
    in_name text,
    in_accounting_point_id bigint,
    in_service_provider_id bigint,
    in_technology text,
    in_valid_from timestamptz DEFAULT '2023-05-01 00:00:00 Europe/Oslo'
)
RETURNS bigint
AS $$
DECLARE
  l_cu_id bigint;
  l_end_user_id bigint;
  l_previous_party text := current_setting('flex.current_party', true);
  i integer;
BEGIN
  SELECT apeu.end_user_id INTO l_end_user_id
  FROM flex.accounting_point_end_user apeu
  WHERE apeu.accounting_point_id = in_accounting_point_id
    AND apeu.valid_time_range @> in_valid_from;

  -- the unit is created by the service provider
  PERFORM set_config(
    'flex.current_party', in_service_provider_id::text, true
  );

  INSERT INTO flex.controllable_unit (
    name, start_date, regulation_direction, maximum_active_power,
    accounting_point_id
  )
  VALUES (
    in_name, '2020-01-01', 'both', 15.0, in_accounting_point_id
  )
  RETURNING id INTO l_cu_id;

  PERFORM set_config(
    'flex.current_party', coalesce(l_previous_party, ''), true
  );

  INSERT INTO flex.controllable_unit_service_provider (
    controllable_unit_id, service_provider_id, end_user_id,
    contract_reference, valid_time_range
  )
  VALUES (
    l_cu_id, in_service_provider_id, l_end_user_id,
    public.uuid_generate_v4()::text, tstzrange(in_valid_from, null, '[)')
  );

  FOR i IN 1..3 LOOP
    PERFORM test_data.technical_resource(
      in_name || ' Unit #' || i, l_cu_id, in_technology
    );
  END LOOP;

  UPDATE flex.controllable_unit SET status = 'active' WHERE id = l_cu_id;

  RETURN l_cu_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;
