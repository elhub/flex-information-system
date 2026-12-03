--liquibase formatted sql

-- changeset flex:operations-metrics-view-drop endDelimiter:;
-- The event metrics were based on the `processed` flag of the events.
DROP VIEW IF EXISTS operations.metrics;
