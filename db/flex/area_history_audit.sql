--liquibase formatted sql
-- GENERATED CODE -- DO NOT EDIT

-- changeset flex:area-history-table-create endDelimiter:--
CREATE TABLE IF NOT EXISTS
flex.area_history (
    history_id bigint PRIMARY KEY NOT NULL
    DEFAULT nextval(
        pg_get_serial_sequence(
            'flex.area',
            'id'
        )
    ),
    LIKE flex.area,
    replaced_by bigint NOT NULL
);

-- changeset flex:area-history-id-index endDelimiter:--
CREATE INDEX IF NOT EXISTS
area_history_id_idx
ON flex.area_history (id);

-- changeset flex:area-history-rls endDelimiter:--
ALTER TABLE IF EXISTS
flex.area_history
ENABLE ROW LEVEL SECURITY;

-- changeset flex:area-audit-current endDelimiter:--
CREATE OR REPLACE TRIGGER
area_audit_current
BEFORE INSERT OR UPDATE
ON flex.area
FOR EACH ROW EXECUTE PROCEDURE audit.current(
    'flex.current_identity'
);

-- changeset flex:area-audit-history endDelimiter:--
CREATE OR REPLACE TRIGGER
area_audit_history
AFTER UPDATE OR DELETE
ON flex.area
FOR EACH ROW EXECUTE PROCEDURE audit.history(
    'flex.current_identity'
);
