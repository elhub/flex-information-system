--liquibase formatted sql
-- Manually managed file

-- changeset flex:event-consumer-rls runOnChange:true endDelimiter:;
ALTER TABLE IF EXISTS event_consumer ENABLE ROW LEVEL SECURITY;

-- internal
GRANT SELECT, INSERT, UPDATE ON event_consumer
TO flex_internal_event_notification;
DROP POLICY IF EXISTS "EVENT_CONSUMER_INTERNAL_EVENT_NOTIFICATION"
ON event_consumer;
CREATE POLICY "EVENT_CONSUMER_INTERNAL_EVENT_NOTIFICATION" ON event_consumer
FOR ALL
TO flex_internal_event_notification
USING (true)
WITH CHECK (true);
