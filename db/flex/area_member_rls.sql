--liquibase formatted sql
-- Manually managed file

-- changeset flex:area-member-rls runOnChange:true endDelimiter:;
ALTER TABLE IF EXISTS area_member ENABLE ROW LEVEL SECURITY;

-- RLS: ARM-FISO001
GRANT SELECT ON area_member TO flex_flexibility_information_system_operator;
DROP POLICY IF EXISTS "ARM_FISO001" ON area_member;
CREATE POLICY "ARM_FISO001" ON area_member
FOR SELECT
TO flex_flexibility_information_system_operator
USING (true);

-- RLS: ARM-SO001
GRANT SELECT ON area_member TO flex_system_operator;
DROP POLICY IF EXISTS "ARM_SO001" ON area_member;
CREATE POLICY "ARM_SO001" ON area_member
FOR SELECT
TO flex_system_operator
USING (true);
