--liquibase formatted sql
-- GENERATED CODE -- DO NOT EDIT (scripts/openapi_to_db.py)
-- noqa: disable=RF04,ST06
-- RF04 - Keywords should not be used as identifiers.
-- ST06 - Select wildcards then simple targets before calculations and aggregates.

-- changeset flex:api-party-membership-setting-create endDelimiter:-- runOnChange:true
CREATE OR REPLACE VIEW
api.party_membership_setting
WITH (security_invoker = true) AS (
    SELECT
        id,
        recorded_by,
        lower(record_time_range) AS recorded_at,
        party_membership_id,
        email_notifications_enabled
    FROM flex.party_membership_setting
);
