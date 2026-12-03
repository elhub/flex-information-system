--liquibase formatted sql
-- Manually managed file

-- The history table is created by service_providing_group_membership_history_audit.sql,
-- so this file must be included after the history tables in the changelog.

-- Lookup of the memberships of a SPG, including deleted ones (used by
-- spg_cu_snapshot and the grid prequalification substation power view).
-- changeset flex:service-providing-group-membership-history-spg-idx runOnChange:true endDelimiter:-- runInTransaction:false
CREATE INDEX CONCURRENTLY IF NOT EXISTS
service_providing_group_membership_history_spg_idx
ON service_providing_group_membership_history (service_providing_group_id);
