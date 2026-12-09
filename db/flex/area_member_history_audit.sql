--liquibase formatted sql
-- GENERATED CODE -- DO NOT EDIT

-- changeset flex:area-member-history-table-create endDelimiter:--
CREATE TABLE IF NOT EXISTS
flex.area_member_history (
    history_id bigint PRIMARY KEY NOT NULL
    DEFAULT nextval(
        pg_get_serial_sequence(
            'flex.area_member',
            'id'
        )
    ),
    LIKE flex.area_member,
    replaced_by bigint NOT NULL
);

-- changeset flex:area-member-history-id-index endDelimiter:--
CREATE INDEX IF NOT EXISTS
area_member_history_id_idx
ON flex.area_member_history (id);

-- changeset flex:area-member-history-rls endDelimiter:--
ALTER TABLE IF EXISTS
flex.area_member_history
ENABLE ROW LEVEL SECURITY;

-- changeset flex:area-member-audit-current endDelimiter:--
CREATE OR REPLACE TRIGGER
area_member_audit_current
BEFORE INSERT OR UPDATE
ON flex.area_member
FOR EACH ROW EXECUTE PROCEDURE audit.current(
    'flex.current_identity'
);

-- changeset flex:area-member-audit-history endDelimiter:--
CREATE OR REPLACE TRIGGER
area_member_audit_history
AFTER UPDATE OR DELETE
ON flex.area_member
FOR EACH ROW EXECUTE PROCEDURE audit.history(
    'flex.current_identity'
);
