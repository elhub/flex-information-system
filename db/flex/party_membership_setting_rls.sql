--liquibase formatted sql
-- Manually managed file

-- changeset flex:party-membership-setting-rls runOnChange:true endDelimiter:;
ALTER TABLE IF EXISTS party_membership_setting ENABLE ROW LEVEL SECURITY;

-- RLS: PTYMS-ENT001
GRANT SELECT, UPDATE ON party_membership_setting TO flex_entity;
DROP POLICY IF EXISTS "PTYMS_ENT001" ON party_membership_setting;
CREATE POLICY "PTYMS_ENT001" ON party_membership_setting
FOR ALL
TO flex_entity
USING (
    EXISTS (
        SELECT 1 FROM party_membership AS pm
        WHERE
            pm.id = party_membership_setting.party_membership_id
            AND pm.entity_id = (SELECT flex.current_entity())
    )
);

-- RLS: PTYMS-FISO001
GRANT SELECT ON party_membership_setting
TO flex_flexibility_information_system_operator;
DROP POLICY IF EXISTS "PTYMS_FISO001" ON party_membership_setting;
CREATE POLICY "PTYMS_FISO001" ON party_membership_setting
FOR SELECT
TO flex_flexibility_information_system_operator
USING (true);

-- internal: used by the mail jobs to respect the email notification settings
GRANT SELECT ON party_membership_setting
TO flex_internal_event_notification;
DROP POLICY IF EXISTS "PTYMS_INTERNAL_EVENT_NOTIFICATION" ON party_membership_setting;
CREATE POLICY "PTYMS_INTERNAL_EVENT_NOTIFICATION" ON party_membership_setting
FOR SELECT
TO flex_internal_event_notification
USING (true);
