# Event consumers

How the system acts on events, for example creating notifications, sending an
email or calling a remote service.

## The problem

Events are captured in `flex.event` by triggers (transactional outbox, see
[notification](notification.md)). Several things must act on them, and each
needs its own progress. A single `processed` flag on the event cannot say who
has handled what.

The design follows these constraints:

- every action has its own progress, so a slow or failing action does not hold
  up the others
- an event must not cause the same action twice, and where a duplicate is
  possible it must be harmless (idempotency key)
- recipients are decided from the state at event time (history tables)
- moving to Kafka or a similar platform should not require rewriting the
  consumers

A remote call cannot join our database transaction, so "exactly once" is not
possible. The best we get is **at-least-once with an idempotency key**.

## Design

Each action is an **event consumer**, like a Kafka consumer. All consumers run
inside the `event-worker` job, and each one keeps its own **position**: the ID
of the last event it has handled.

```mermaid
flowchart LR
    T[trigger] --> E[(flex.event)]
    E --> R1[runner: notification]
    E --> R2[runner: other consumer]
    R1 --> C1[NotificationConsumer] --> N[(api.notification)]
    R2 --> C2[EventConsumer] --> X[[mail, remote service, ...]]
    R1 <--> P[(flex.event_consumer)]
    R2 <--> P
```

- **`EventConsumer`** is the interface of every consumer. It has a `name`
  (the key of its position, so it never changes), a `startFrom` (`LATEST` by
  default), a cheap `handles(event)` filter and `handle(event)`.
- **`EventConsumerRunner`** owns everything else: it reads the position,
  fetches events, gives them to the consumer one by one, in order, and moves
  the position after `handle` succeeds. The position is hidden from the
  consumer.
- **`flex.event_consumer`** has one row per consumer (`name`, `last_event_id`,
  `updated_at`).
- **`EventWorkerJob`** registers the consumers and starts one coroutine for
  each, on its own thread named `event-consumer-<name>`. A consumer that
  crashes is restarted with a backoff and does not stop the others.

### Handling one event

```mermaid
sequenceDiagram
    participant R as Runner
    participant DB as Database
    participant C as Consumer
    R->>DB: take lock of the consumer
    R->>DB: read position
    loop every poll
        R->>DB: events after position, old enough
        loop each event the consumer handles
            R->>C: handle(event)
            alt failed
                C-->>R: error, log and retry with backoff
            else handled
                R->>DB: move position to the event
            end
        end
    end
```

- Events are handled **one at a time**. The failing unit is one event, and the
  event volume is low enough that one small write per event does not matter.
  Events the consumer does not handle (`handles` is false) move the position
  without a write per event.
- The runner does not hold a transaction around `handle`. A consumer that only
  writes to our database does so in its own transaction, and a consumer that
  calls a remote service never keeps a transaction open during the call.
- **A crash between `handle` and the position update repeats that event.**
  Delivery is at-least-once, so `handle` must be idempotent. Use the event ID
  as the idempotency key. Notifications use `ON CONFLICT DO NOTHING`.
- **A failing event blocks that consumer** and is retried with a capped
  exponential backoff (1 second up to 60 seconds). Every failure is logged
  with the consumer name, the event ID and the reason. Other consumers are not
  affected. This is the same as a Kafka consumer that is stuck on a record.
- A consumer that throws outside `handle` (for example when the database is
  unavailable) is restarted by the runner after a backoff. It takes its lock
  again and continues from the position in the database.

### Reading events safely

`flex.event.id` is given out when the event is inserted, not when it is
committed. Transaction A can get ID 10, transaction B ID 11, and B can commit
first. A consumer that has read up to 11 would never see 10.

To avoid it, events are only read once they were recorded at least 30 seconds
ago (a constant in `EventRepository`).

```mermaid
flowchart LR
    A["id 10, tx A (not committed)"] -.- W["wait 30 seconds"]
    B["id 11, tx B (committed)"] --> W
    W -->|"both committed and old enough"| R[read 10, then 11]
```

- `recorded_at` is when the transaction **started**, not when it committed.
  Events are read in ID order and the read **stops at the first event that is
  too recent**, even if later events are old enough, because an event with a
  higher ID can have an earlier start time.
- **The delay must be more than twice the longest transaction that records
  events.** Transaction A inserted ID 10 before B inserted ID 11, so A started
  at most one maximum transaction length before B's insert. With a 30 second
  delay, transactions must finish within 15 seconds.
- **This is an assumption, not a guarantee.** Nothing in the database enforces
  a maximum transaction length. Events from a transaction that commits after
  the delay may be skipped by consumers, silently. Limiting the transaction
  length of the roles that record events (for example
  `idle_in_transaction_session_timeout`, `statement_timeout`, or
  `transaction_timeout` on PostgreSQL 17 or newer) makes it true.
- All database sessions must use the same `TimeZone`, since `recorded_at` is
  stored from a timestamp without time zone.
- Events reach consumers about 30 seconds after they were recorded.

### A new consumer

- `startFrom = LATEST` (default): start with the events that have not been read
  yet, so nobody gets an action for old events. Use `StartFrom.EARLIEST` to
  handle everything that exists, for example to fill a new derived table.
- To replay events or skip a broken one, an operator moves the consumer's row
  in `flex.event_consumer`.

### Running more than one instance

During a rolling deploy two workers can overlap. Each consumer takes a
database advisory lock for as long as it runs, so only one instance of a
consumer runs at a time, and the other waits and tries again. The lock is
released if the process or the connection dies. Because the lock belongs to
that connection, the runner checks before every poll that the connection is
still alive. If it is not, the lock is lost and another instance may have taken
over, so the consumer stops and starts again with a backoff, taking the lock
again before it handles more events. Every consumer needs two connections (one
for the lock, one for work), and the job refuses to start if the connection
pool is too small.

## The notification consumer

The `notification` consumer creates the notifications of an event for the
parties that should know about it, see [notification](notification.md). It
marks every event as processed after handling it, also the ones without
notifications. This keeps the `processed` flag of `flex.event` up to date for
as long as the column exists, and is removed together with the column.

## Adding an action

1. Implement `EventConsumer` with a unique `name`.
2. Decide from the event and the history at `recorded_at`, like the
   [notification policy](notification.md#picking-recipients).
3. Make `handle` idempotent, and pass the event ID as idempotency key to
   anything outside the database. Document whether a duplicate is harmless, or
   possible and accepted (a rare duplicate email, for example).
4. Add it to `EventWorkerModule`.
5. Use timeouts on remote calls. A call that hangs holds up that consumer.

## Alternatives

- **Reading by transaction ID instead of a delay.** A `tx_id xid8` column on
  `flex.event` (default `pg_current_xact_id()`) and reading only events with
  `tx_id < pg_snapshot_xmin(pg_current_snapshot())`, with the position as
  `(tx_id, id)`. It does not depend on how long transactions are, but any long
  running transaction in the database holds back all consumers, and the table
  needs a new column. Add it without a default and set the default afterwards,
  since a volatile default rewrites the table.
- **Moving to Kafka or a similar platform.** The outbox stays the source of
  truth and `flex.event` is published to a topic.
    - Log based capture (Debezium or similar) reads the database log and needs
      nothing from this design. A publisher inside the worker would be one more
      consumer, and a remote call that follows the rules above.
    - The consumer `name` becomes the consumer group ID, the position becomes
      the offset, and the runner swaps the database reader for a Kafka
      consumer. The `EventConsumer` implementations stay unchanged, as they
      only see events.
    - Offsets are committed separately from our database writes, just like the
      position now, so consumers already have to be idempotent.
