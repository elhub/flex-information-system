--liquibase formatted sql
-- GENERATED CODE -- DO NOT EDIT (scripts/openapi_to_db.py)
-- noqa: disable=RF04,ST06
-- RF04 - Keywords should not be used as identifiers.
-- ST06 - Select wildcards then simple targets before calculations and aggregates.

-- changeset flex:grid-area-member-create endDelimiter:-- runOnChange:true
CREATE OR REPLACE VIEW
grid.area_member
WITH (security_invoker = true) AS (
    SELECT
        id,
        recorded_by,
        lower(record_time_range) AS recorded_at,
        area_id,
        substation_cluster_id,
        line_id
    FROM flex.area_member
);
