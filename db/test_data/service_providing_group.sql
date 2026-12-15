--liquibase formatted sql
-- service providing group test data
-- see docs/guides/test-data.md

-- changeset flex:test-data-service-providing-group runOnChange:true endDelimiter:--
-- Add a new service providing group
CREATE OR REPLACE FUNCTION test_data.service_providing_group(
    in_name text,
    in_service_provider_id bigint,
    in_bidding_zone text DEFAULT 'NO3'
)
RETURNS bigint
AS $$
DECLARE
  l_spg_id bigint;
BEGIN
  INSERT INTO flex.service_providing_group (
    name, service_provider_id, bidding_zone
  )
  VALUES (in_name, in_service_provider_id, in_bidding_zone)
  RETURNING id INTO l_spg_id;

  RETURN l_spg_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-service-providing-group-membership runOnChange:true endDelimiter:--
-- Make a controllable unit a member of a service providing group
CREATE OR REPLACE FUNCTION test_data.service_providing_group_membership(
    in_controllable_unit_id bigint,
    in_service_providing_group_id bigint,
    in_valid_from timestamptz DEFAULT '2023-05-01 00:00:00 Europe/Oslo'
)
RETURNS void
AS $$
BEGIN
  INSERT INTO flex.service_providing_group_membership (
    controllable_unit_id, service_providing_group_id, valid_time_range
  )
  VALUES (
    in_controllable_unit_id, in_service_providing_group_id,
    tstzrange(in_valid_from, null, '[)')
  );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-service-providing-group-activate runOnChange:true endDelimiter:--
-- Activate a service providing group, which needs at least one member.
-- Activating it creates the grid prequalifications, which are put in progress.
CREATE OR REPLACE FUNCTION test_data.activate_service_providing_group(
    in_service_providing_group_id bigint
)
RETURNS void
AS $$
BEGIN
  UPDATE flex.service_providing_group SET status = 'active'
  WHERE id = in_service_providing_group_id;

  UPDATE flex.service_providing_group_grid_prequalification
  SET status = 'in_progress'
  WHERE service_providing_group_id = in_service_providing_group_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;
