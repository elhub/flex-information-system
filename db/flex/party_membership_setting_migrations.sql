--liquibase formatted sql
-- Manually managed file

-- changeset flex:party-membership-setting-backfill runOnChange:false endDelimiter:;
INSERT INTO flex.party_membership_setting (party_membership_id)
SELECT pm.id
FROM flex.party_membership AS pm
WHERE NOT EXISTS (
        SELECT 1
        FROM flex.party_membership_setting AS pms
        WHERE pms.party_membership_id = pm.id
    );
