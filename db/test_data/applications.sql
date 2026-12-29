--liquibase formatted sql
-- product type and product application test data
-- see docs/guides/test-data.md

-- changeset flex:test-data-system-operator-product-type runOnChange:true endDelimiter:--
-- Add a product type to a system operator, if it is not already there
CREATE OR REPLACE FUNCTION test_data.system_operator_product_type(
    in_system_operator_id bigint,
    in_product_type text DEFAULT 'manual_frequency_restoration'
)
RETURNS bigint
AS $$
DECLARE
  l_product_type_id bigint;
BEGIN
  SELECT pt.id INTO l_product_type_id
  FROM flex.product_type pt WHERE pt.business_id = in_product_type;

  INSERT INTO flex.system_operator_product_type (
    system_operator_id, product_type_id
  )
  SELECT in_system_operator_id, l_product_type_id
  WHERE NOT EXISTS (
    SELECT 1 FROM flex.system_operator_product_type sopt
    WHERE sopt.system_operator_id = in_system_operator_id
      AND sopt.product_type_id = l_product_type_id
  );

  RETURN l_product_type_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-service-provider-product-application runOnChange:true endDelimiter:--
-- Add a qualified product application from a service provider to a system
-- operator, with a comment
CREATE OR REPLACE FUNCTION test_data.service_provider_product_application(
    in_service_provider_id bigint,
    in_system_operator_id bigint,
    in_product_type_id bigint
)
RETURNS bigint
AS $$
DECLARE
  l_id bigint;
BEGIN
  INSERT INTO flex.service_provider_product_application (
    service_provider_id, system_operator_id, product_type_ids
  )
  VALUES (
    in_service_provider_id, in_system_operator_id, ARRAY[in_product_type_id]
  )
  RETURNING id INTO l_id;

  UPDATE flex.service_provider_product_application
  SET status = 'qualified', qualified_at = current_timestamp
  WHERE id = l_id;

  INSERT INTO flex.service_provider_product_application_comment (
    service_provider_product_application_id, visibility, content
  )
  VALUES (l_id, 'any_involved_party', 'Test Comment');

  RETURN l_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;

-- changeset flex:test-data-service-providing-group-product-application runOnChange:true endDelimiter:--
-- Add a product application for a service providing group, moved to
-- prequalification
CREATE OR REPLACE FUNCTION test_data.service_providing_group_product_application(
    in_service_providing_group_id bigint,
    in_procuring_system_operator_id bigint,
    in_product_type_id bigint
)
RETURNS bigint
AS $$
DECLARE
  l_id bigint;
BEGIN
  INSERT INTO flex.service_providing_group_product_application (
    service_providing_group_id, procuring_system_operator_id,
    product_type_ids, maximum_active_power_up, maximum_active_power_down,
    ramping_capability, ramping_description
  )
  VALUES (
    in_service_providing_group_id, in_procuring_system_operator_id,
    ARRAY[in_product_type_id], 7, 7, 'always', 'Ramping details'
  )
  RETURNING id INTO l_id;

  UPDATE flex.service_providing_group_product_application
  SET status = 'prequalification', complete_at = current_timestamp
  WHERE id = l_id;

  RETURN l_id;
END;
$$ LANGUAGE plpgsql SECURITY DEFINER VOLATILE;
