--liquibase formatted sql
-- account test data
-- see docs/guides/test-data.md

-- changeset flex:test-data-account runOnChange:true endDelimiter:--
-- Add a test account: personal and professional entities plus the
-- organisations with their parties, optionally membership of the FISO party,
-- the metering grid areas and accounting points of the CSO parties, and the
-- simple_spg scenario.
-- Safe to repeat.
CREATE OR REPLACE FUNCTION test_data.account(
    in_user_id bigint,
    in_first_name text,
    in_last_name text,
    in_fiso boolean
)
RETURNS void
AS $$
DECLARE
  -- organisations to create, in order; org and GLN increments follow the order
  l_organisations constant jsonb := '[
    {"name": "CSO AS", "parties": [
      {"name": "CSO Alpha", "type": "system_operator"},
      {"name": "CSO Beta", "type": "system_operator"}
    ]},
    {"name": "PSO AS", "parties": [
      {"name": "PSO", "type": "system_operator"}
    ]},
    {"name": "SP AS", "parties": [
      {"name": "SP Gamma", "type": "service_provider"},
      {"name": "SP Delta", "type": "service_provider"}
    ]},
    {"name": "Kraft AS", "parties": [
      {"name": "Kraft ES", "type": "energy_supplier"},
      {"name": "Kraft BRP", "type": "balance_responsible_party"}
    ]},
    {"name": "Strøm AS", "parties": [
      {"name": "Strøm ES", "type": "energy_supplier"},
      {"name": "Strøm BRP", "type": "balance_responsible_party"}
    ]}
  ]';
  l_mgas_per_cso constant bigint := 5;
  l_accounting_points_per_mga constant bigint := 100;
  l_org jsonb;
  l_org_increment bigint := 0;
  l_gln_increment bigint := 1;
  l_professional_id bigint;
  l_personal_id bigint;
  l_end_user_org_id bigint;
  l_kraft_es_id bigint;
  l_kraft_brp_id bigint;
  l_strom_es_id bigint;
  l_strom_brp_id bigint;
  l_kraft_eu_id bigint;
  l_strom_eu_id bigint;
  l_cso_id bigint;
  l_mga_increment bigint := 0;
  l_mga_id bigint;
  i bigint;
BEGIN
  l_personal_id :=
    test_data.entity_personal(in_user_id, in_first_name, in_last_name);
  l_professional_id :=
    test_data.entity_professional(in_first_name, in_last_name);

  FOR l_org IN SELECT jsonb_array_elements(l_organisations) LOOP
    l_org_increment := l_org_increment + 1;

    PERFORM test_data.organisation(
      in_user_id => in_user_id,
      in_org_increment => l_org_increment,
      in_org_name => in_first_name || ' ' || (l_org ->> 'name'),
      in_member_entity_id => l_professional_id,
      in_parties => (
        SELECT jsonb_agg(jsonb_build_object(
          'name', in_first_name || ' ' || (p ->> 'name'), 'type', p ->> 'type'
        ))
        FROM jsonb_array_elements(l_org -> 'parties') AS p
      ),
      in_gln_increment_start => l_gln_increment
    );

    l_gln_increment := l_gln_increment + jsonb_array_length(l_org -> 'parties');
  END LOOP;

  -- organisation end user, owning an end_user party
  l_org_increment := l_org_increment + 1;
  l_end_user_org_id := test_data.organisation_entity(
    in_first_name || ' Strømkunde AS',
    test_data.org_number(in_user_id, l_org_increment)
  );
  l_strom_eu_id := test_data.party(
    in_owner_entity_id => l_end_user_org_id,
    in_member_entity_id => l_end_user_org_id,
    in_party_name => in_first_name || ' Strømkunde EU',
    in_party_type => 'end_user'
  );
  SELECT p.id INTO l_kraft_eu_id FROM flex.party p
  WHERE p.entity_id = l_personal_id AND p.type = 'end_user';

  SELECT p.id INTO l_kraft_es_id FROM flex.party p
  WHERE p.business_id = test_data.gln(in_user_id, 6)
    AND p.type = 'energy_supplier';
  SELECT p.id INTO l_kraft_brp_id FROM flex.party p
  WHERE p.business_id = test_data.gln(in_user_id, 7)
    AND p.type = 'balance_responsible_party';
  SELECT p.id INTO l_strom_es_id FROM flex.party p
  WHERE p.business_id = test_data.gln(in_user_id, 8)
    AND p.type = 'energy_supplier';
  SELECT p.id INTO l_strom_brp_id FROM flex.party p
  WHERE p.business_id = test_data.gln(in_user_id, 9)
    AND p.type = 'balance_responsible_party';

  -- MGAs are numbered across the CSO parties, which also sets the price area
  FOR l_cso_id IN
    SELECT p.id FROM flex.party p
    WHERE p.type = 'system_operator'
      AND p.business_id IN (
        test_data.gln(in_user_id, 1), test_data.gln(in_user_id, 2)
      )
    ORDER BY p.business_id
  LOOP
    FOR i IN 1..l_mgas_per_cso LOOP
      l_mga_increment := l_mga_increment + 1;

      l_mga_id := test_data.metering_grid_area(
        in_user_id, l_mga_increment,
        in_first_name || ' MGA ' || l_mga_increment, l_cso_id
      );

      PERFORM test_data.balance_responsibility(
        l_mga_id, l_kraft_es_id, l_kraft_brp_id
      );
      PERFORM test_data.balance_responsibility(
        l_mga_id, l_strom_es_id, l_strom_brp_id
      );

      -- odd accounting points go to Kraft, even to Strøm
      PERFORM test_data.accounting_points(
        in_user_id, l_mga_increment, l_mga_id, l_accounting_points_per_mga,
        ARRAY[l_kraft_es_id, l_strom_es_id],
        ARRAY[l_kraft_eu_id, l_strom_eu_id]
      );
    END LOOP;
  END LOOP;

  PERFORM test_data.scenario_simple_spg(
    in_user_id, in_first_name || ' Simple SPG'
  );

  IF in_fiso THEN
    PERFORM test_data.grant_fiso(l_professional_id);
  END IF;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;
