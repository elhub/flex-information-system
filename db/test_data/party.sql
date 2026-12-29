--liquibase formatted sql
-- party test data
-- see docs/guides/test-data.md

-- changeset flex:test-data-default-scopes runOnChange:true endDelimiter:--
-- Scopes given to every test party membership and client
CREATE OR REPLACE FUNCTION test_data.default_scopes()
RETURNS text[]
AS $$
    SELECT '{manage:data, read:grid, manage:auth, manage:attachment}'::text[];
$$ LANGUAGE sql IMMUTABLE;

-- changeset flex:test-data-party-membership runOnChange:true endDelimiter:--
-- Make an entity a member of a party, if it is not already
CREATE OR REPLACE FUNCTION test_data.party_membership(
    in_entity_id bigint,
    in_party_id bigint,
    in_scopes text[] DEFAULT test_data.default_scopes()
)
RETURNS void
AS $$
BEGIN
  INSERT INTO flex.party_membership (entity_id, party_id, scopes)
  VALUES (in_entity_id, in_party_id, in_scopes)
  ON CONFLICT (party_id, entity_id) DO NOTHING;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-party runOnChange:true endDelimiter:--
-- Add an active party owned by an entity, with a membership for the member
-- entity and, optionally, a client. The business id is a GLN when given, or an
-- organisation number for organisation parties. A
-- party with the same GLN and type, or without a GLN the same owner and name,
-- is reused.
CREATE OR REPLACE FUNCTION test_data.party(
    in_owner_entity_id bigint,
    in_member_entity_id bigint,
    in_party_name text,
    in_party_type text,
    in_business_id text DEFAULT null,
    in_with_client boolean DEFAULT null,
    in_scopes text[] DEFAULT test_data.default_scopes()
)
RETURNS bigint
AS $$
DECLARE
  l_party_id bigint;
BEGIN
  IF in_business_id IS NOT NULL THEN
    SELECT p.id INTO l_party_id FROM flex.party p
    WHERE p.business_id = in_business_id AND p.type = in_party_type;
  ELSE
    SELECT p.id INTO l_party_id FROM flex.party p
    WHERE p.entity_id = in_owner_entity_id AND p.name = in_party_name;
  END IF;

  IF l_party_id IS NULL THEN
    INSERT INTO flex.party (
      name, type, role, business_id, business_id_type, entity_id
    )
    VALUES (
      in_party_name, in_party_type, 'flex_' || in_party_type,
      coalesce(in_business_id, public.uuid_generate_v4()::text),
      CASE
        WHEN in_party_type = 'organisation' THEN 'org'
        WHEN in_business_id IS NOT NULL THEN 'gln'
        ELSE 'uuid'
      END,
      in_owner_entity_id
    )
    RETURNING id INTO l_party_id;

    -- parties are created as 'new' and then activated, like in real usage
    UPDATE flex.party SET status = 'active' WHERE id = l_party_id;
  END IF;

  PERFORM test_data.party_membership(
    in_member_entity_id, l_party_id, in_scopes
  );

  -- by default, only SP and SO parties get a client
  IF coalesce(
    in_with_client,
    in_party_type IN ('service_provider', 'system_operator')
  ) THEN
    INSERT INTO flex.entity_client (entity_id, party_id, name, scopes)
    SELECT
      in_owner_entity_id, l_party_id, in_party_name || ' Client', in_scopes
    WHERE NOT EXISTS (
      SELECT 1 FROM flex.entity_client ec
      WHERE ec.party_id = l_party_id AND ec.name = in_party_name || ' Client'
    );
  END IF;

  RETURN l_party_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-organisation-entity runOnChange:true endDelimiter:--
-- Add an organisation entity, identified by its organisation number, with an
-- organisation party that the member entity can act for
CREATE OR REPLACE FUNCTION test_data.organisation_entity(
    in_org_name text,
    in_org_number text,
    in_member_entity_id bigint DEFAULT null
)
RETURNS bigint
AS $$
DECLARE
  l_org_entity_id bigint;
BEGIN
  l_org_entity_id := test_data.entity(
    in_org_name, 'organisation', in_org_number, 'org'
  );

  PERFORM test_data.party(
    in_owner_entity_id => l_org_entity_id,
    in_member_entity_id => coalesce(in_member_entity_id, l_org_entity_id),
    in_party_name => in_org_name,
    in_party_type => 'organisation',
    in_business_id => in_org_number
  );

  RETURN l_org_entity_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-organisation runOnChange:true endDelimiter:--
-- Add an organisation entity, with an organisation party, and market parties that the member entity can
-- act for. The parties are given as a JSON array of objects with name and
-- type. Party GLNs are numbered from the given increment.
CREATE OR REPLACE FUNCTION test_data.organisation(
    in_user_id bigint,
    in_org_increment bigint,
    in_org_name text,
    in_member_entity_id bigint,
    in_parties jsonb,
    in_gln_increment_start bigint
)
RETURNS bigint
AS $$
DECLARE
  l_org_entity_id bigint;
  l_party jsonb;
  l_gln_increment bigint := in_gln_increment_start;
BEGIN
  l_org_entity_id := test_data.organisation_entity(
    in_org_name, test_data.org_number(in_user_id, in_org_increment),
    in_member_entity_id
  );

  FOR l_party IN SELECT jsonb_array_elements(in_parties) LOOP
    PERFORM test_data.party(
      in_owner_entity_id => l_org_entity_id,
      in_member_entity_id => in_member_entity_id,
      in_party_name => l_party ->> 'name',
      in_party_type => l_party ->> 'type',
      in_business_id => test_data.gln(in_user_id, l_gln_increment)
    );
    l_gln_increment := l_gln_increment + 1;
  END LOOP;

  RETURN l_org_entity_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-ensure-fiso runOnChange:true endDelimiter:--
-- Get the one FISO party in the system, creating it with its organisation
-- entity if it does not exist. Uses user 0, which no test account uses.
CREATE OR REPLACE FUNCTION test_data.ensure_fiso()
RETURNS bigint
AS $$
DECLARE
  l_party_id bigint;
  l_org_entity_id bigint;
BEGIN
  SELECT p.id INTO l_party_id FROM flex.party p
  WHERE p.type = 'flexibility_information_system_operator';
  IF FOUND THEN
    RETURN l_party_id;
  END IF;

  l_org_entity_id := test_data.organisation_entity(
    'Felles FISO AS', test_data.org_number(0, 1)
  );

  RETURN test_data.party(
    in_owner_entity_id => l_org_entity_id,
    in_member_entity_id => l_org_entity_id,
    in_party_name => 'Felles FISO',
    in_party_type => 'flexibility_information_system_operator',
    in_business_id => test_data.gln(0, 1)
  );
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-grant-fiso runOnChange:true endDelimiter:--
-- Make an entity a member of the FISO party, creating the FISO if needed
CREATE OR REPLACE FUNCTION test_data.grant_fiso(in_entity_id bigint)
RETURNS void
AS $$
    SELECT test_data.party_membership(in_entity_id, test_data.ensure_fiso());
$$ LANGUAGE sql SECURITY DEFINER VOLATILE;
