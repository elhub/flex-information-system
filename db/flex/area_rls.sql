--liquibase formatted sql
-- Manually managed file

-- changeset flex:area-rls runOnChange:true endDelimiter:;
ALTER TABLE IF EXISTS area ENABLE ROW LEVEL SECURITY;

-- RLS: AR-FISO001
GRANT SELECT ON area TO flex_flexibility_information_system_operator;
DROP POLICY IF EXISTS "AR_FISO001" ON area;
CREATE POLICY "AR_FISO001" ON area
FOR SELECT
TO flex_flexibility_information_system_operator
USING (true);

-- RLS: AR-SO001
GRANT SELECT ON area TO flex_system_operator;
DROP POLICY IF EXISTS "AR_SO001" ON area;
CREATE POLICY "AR_SO001" ON area
FOR SELECT
TO flex_system_operator
USING (true);
