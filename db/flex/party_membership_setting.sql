--liquibase formatted sql
-- Manually managed file

-- changeset flex:party-membership-setting-create runOnChange:false endDelimiter:--
CREATE TABLE IF NOT EXISTS party_membership_setting (
    id bigint PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
    party_membership_id bigint NOT NULL,
    email_notifications_enabled boolean NOT NULL DEFAULT true,
    record_time_range tstzrange NOT NULL DEFAULT tstzrange(
        localtimestamp, null, '[)'
    ),
    recorded_by bigint NOT NULL DEFAULT current_identity(),
    CONSTRAINT fk_party_membership_setting_party_membership_id
    FOREIGN KEY (party_membership_id)
    REFERENCES party_membership (id) ON DELETE CASCADE,
    CONSTRAINT uk_party_membership_setting_party_membership_id
    UNIQUE (party_membership_id)
);

-- changeset flex:party-membership-setting-drop-create-setting runOnChange:true endDelimiter:--
-- Replaced by party_membership_create_settings
DROP TRIGGER IF EXISTS party_membership_create_setting ON party_membership;
DROP FUNCTION IF EXISTS party_membership_create_setting();

-- changeset flex:party-membership-setting-create-function runOnChange:true endDelimiter:--
-- Security definer since the one adding the membership is not allowed to
-- write settings. Every party membership has exactly one settings record.
CREATE OR REPLACE FUNCTION party_membership_create_settings()
RETURNS trigger
SECURITY DEFINER
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO flex.party_membership_setting (party_membership_id)
    VALUES (NEW.id);
    RETURN NULL;
END;
$$;

-- changeset flex:party-membership-setting-create-trigger runOnChange:true endDelimiter:--
CREATE OR REPLACE TRIGGER party_membership_create_settings
AFTER INSERT ON party_membership
FOR EACH ROW
EXECUTE FUNCTION party_membership_create_settings();
