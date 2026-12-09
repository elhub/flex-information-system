--liquibase formatted sql
-- GENERATED CODE -- DO NOT EDIT

-- changeset flex:party-membership-setting-history-table-create endDelimiter:--
CREATE TABLE IF NOT EXISTS
flex.party_membership_setting_history (
    history_id bigint PRIMARY KEY NOT NULL
    DEFAULT nextval(
        pg_get_serial_sequence(
            'flex.party_membership_setting',
            'id'
        )
    ),
    LIKE flex.party_membership_setting,
    replaced_by bigint NOT NULL
);

-- changeset flex:party-membership-setting-history-id-index endDelimiter:--
CREATE INDEX IF NOT EXISTS
party_membership_setting_history_id_idx
ON flex.party_membership_setting_history (id);

-- changeset flex:party-membership-setting-history-rls endDelimiter:--
ALTER TABLE IF EXISTS
flex.party_membership_setting_history
ENABLE ROW LEVEL SECURITY;

-- changeset flex:party-membership-setting-audit-current endDelimiter:--
CREATE OR REPLACE TRIGGER
party_membership_setting_audit_current
BEFORE INSERT OR UPDATE
ON flex.party_membership_setting
FOR EACH ROW EXECUTE PROCEDURE audit.current(
    'flex.current_identity'
);

-- changeset flex:party-membership-setting-audit-history endDelimiter:--
CREATE OR REPLACE TRIGGER
party_membership_setting_audit_history
AFTER UPDATE OR DELETE
ON flex.party_membership_setting
FOR EACH ROW EXECUTE PROCEDURE audit.history(
    'flex.current_identity'
);
