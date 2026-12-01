--liquibase formatted sql
-- Manually managed file
-- noqa: disable=RF04
-- RF04 - Keywords should not be used as identifiers.

-- changeset flex:event-consumer-create runOnChange:false endDelimiter:;
-- The position of each event consumer in the event log: the id of the last
-- event that the consumer has handled.
CREATE TABLE IF NOT EXISTS event_consumer (
    name text PRIMARY KEY,
    last_event_id bigint NOT NULL DEFAULT 0,
    updated_at timestamptz NOT NULL DEFAULT now()
);

-- changeset flex:event-consumer-seed-notification runOnChange:false endDelimiter:;
-- The notification consumer continues where the `processed` flag left off.
-- Events handled after this point are handled again, which is harmless
-- because notifications are created idempotently.
INSERT INTO event_consumer (name, last_event_id)
SELECT
    'notification' AS name,
    coalesce(
        (
            SELECT min(id) - 1
            FROM event
            WHERE NOT processed
        ),
        (SELECT max(id) FROM event),
        0
    ) AS last_event_id
ON CONFLICT DO NOTHING;
