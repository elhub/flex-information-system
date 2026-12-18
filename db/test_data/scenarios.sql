--liquibase formatted sql
-- test data scenarios, built on the other test data functions
-- see docs/guides/test-data.md

-- changeset flex:test-data-scenario-simple-spg runOnChange:true endDelimiter:--
-- Scenario "simple_spg": on top of an existing account, SP Gamma gets a
-- service providing group of three controllable units (one per technology)
-- on new accounting points in the first MGA of CSO Alpha. The SP has a
-- qualified product application, and the group has a product application in
-- prequalification, both towards the PSO for manual frequency restoration.
-- The group name identifies the scenario: if SP Gamma already has a group
-- with that name, its id is returned without adding anything. Use different
-- names to add several groups.
CREATE OR REPLACE FUNCTION test_data.scenario_simple_spg(
    in_user_id bigint,
    in_spg_name text
)
RETURNS bigint
AS $$
DECLARE
  l_pso_id bigint;
  l_sp_id bigint;
  l_es_id bigint;
  l_eu_id bigint;
  l_mga_id bigint;
  l_product_type_id bigint;
  l_spg_id bigint;
  l_ap_id bigint;
  l_cu_id bigint;
  l_technology text;
  l_bidding_zone text;
BEGIN
  SELECT p.id INTO l_pso_id
  FROM flex.party p
  WHERE p.business_id = test_data.gln(in_user_id, 3)
    AND p.type = 'system_operator';
  SELECT p.id INTO l_sp_id FROM flex.party p
  WHERE p.business_id = test_data.gln(in_user_id, 4)
    AND p.type = 'service_provider';
  SELECT p.id INTO l_es_id FROM flex.party p
  WHERE p.business_id = test_data.gln(in_user_id, 6)
    AND p.type = 'energy_supplier';
  SELECT p.id INTO l_eu_id FROM flex.party p
  JOIN flex.entity e ON e.id = p.entity_id
  WHERE p.type = 'end_user' AND e.business_id = test_data.ssn(in_user_id);
  SELECT mga.id INTO l_mga_id FROM flex.metering_grid_area mga
  WHERE mga.business_id = test_data.eic_y(in_user_id, 1);

  SELECT spg.id INTO l_spg_id FROM flex.service_providing_group spg
  WHERE spg.service_provider_id = l_sp_id
    AND spg.name = in_spg_name;
  IF FOUND THEN
    RETURN l_spg_id;
  END IF;

  SELECT mgapa.price_area INTO l_bidding_zone
  FROM flex.metering_grid_area_price_area mgapa
  WHERE mgapa.metering_grid_area_id = l_mga_id;

  IF l_pso_id IS NULL OR l_sp_id IS NULL OR l_es_id IS NULL
    OR l_eu_id IS NULL OR l_mga_id IS NULL THEN
    RAISE EXCEPTION 'test account % does not exist', in_user_id;
  END IF;

  l_product_type_id := test_data.system_operator_product_type(l_pso_id);
  l_spg_id := test_data.service_providing_group(
    in_spg_name, l_sp_id, l_bidding_zone
  );

  FOREACH l_technology IN ARRAY
    ARRAY['ev_charging_device', 'water_heater', 'solar']
  LOOP
    l_ap_id := test_data.accounting_point(
      test_data.gsrn_seq(in_user_id, nextval('test_data.accounting_point_seq')),
      l_mga_id, l_es_id, l_eu_id
    );
    l_cu_id := test_data.controllable_unit(
      in_spg_name || ' ' || l_technology, l_ap_id, l_sp_id,
      l_technology
    );
    PERFORM test_data.service_providing_group_membership(l_cu_id, l_spg_id);
  END LOOP;

  PERFORM test_data.activate_service_providing_group(l_spg_id);

  IF NOT EXISTS (
    SELECT 1 FROM flex.service_provider_product_application sppa
    WHERE sppa.service_provider_id = l_sp_id
      AND sppa.system_operator_id = l_pso_id
      AND l_product_type_id = ANY (sppa.product_type_ids)
  ) THEN
    PERFORM test_data.service_provider_product_application(
      l_sp_id, l_pso_id, l_product_type_id
    );
  END IF;
  PERFORM test_data.service_providing_group_product_application(
    l_spg_id, l_pso_id, l_product_type_id
  );

  UPDATE flex.service_providing_group_grid_prequalification
  SET status = 'in_progress'
  WHERE service_providing_group_id = l_spg_id;

  RETURN l_spg_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;
