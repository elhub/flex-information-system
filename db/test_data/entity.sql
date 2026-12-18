--liquibase formatted sql
-- entity test data
-- see docs/guides/test-data.md

-- changeset flex:test-data-entity runOnChange:true endDelimiter:--
-- Add an entity, or get the existing one with the same business id
CREATE OR REPLACE FUNCTION test_data.entity(
    in_name text,
    in_type text,
    in_business_id text,
    in_business_id_type text
)
RETURNS bigint
AS $$
DECLARE
  l_entity_id bigint;
BEGIN
  INSERT INTO flex.entity (name, type, business_id, business_id_type)
  VALUES (in_name, in_type, in_business_id, in_business_id_type)
  ON CONFLICT (business_id) DO NOTHING
  RETURNING id INTO l_entity_id;

  IF l_entity_id IS NULL THEN
    SELECT e.id INTO l_entity_id FROM flex.entity e
    WHERE e.business_id = in_business_id;
  END IF;

  RETURN l_entity_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-entity-personal runOnChange:true endDelimiter:--
-- Add the personal person-entity (identified by SSN) owning an end_user party
CREATE OR REPLACE FUNCTION test_data.entity_personal(
    in_user_id bigint,
    in_first_name text,
    in_last_name text
)
RETURNS bigint
AS $$
DECLARE
  l_entity_id bigint;
BEGIN
  l_entity_id := test_data.entity(
    in_first_name || ' ' || in_last_name || ' Personal', 'person',
    test_data.ssn(in_user_id), 'pid'
  );

  PERFORM test_data.party(
    in_owner_entity_id => l_entity_id,
    in_member_entity_id => l_entity_id,
    in_party_name => in_first_name || ' EU',
    in_party_type => 'end_user'
  );

  RETURN l_entity_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-entity-professional runOnChange:true endDelimiter:--
-- Add the professional person-entity (identified by email)
CREATE OR REPLACE FUNCTION test_data.entity_professional(
    in_first_name text,
    in_last_name text
)
RETURNS bigint
AS $$
    SELECT test_data.entity(
        in_first_name || ' ' || in_last_name, 'person',
        test_data.email(in_first_name, in_last_name), 'email'
    );
$$ LANGUAGE sql SECURITY DEFINER VOLATILE;
