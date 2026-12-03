package no.elhub.flex.jobs.eventworker.event

import arrow.core.Either
import arrow.core.raise.either
import io.github.oshai.kotlinlogging.KotlinLogging
import no.elhub.flex.jobs.eventworker.consumer.Event
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.query
import no.elhub.flex.shared.db.queryRequiredSingle
import org.koin.core.annotation.Single
import java.time.OffsetDateTime
import kotlin.time.Duration.Companion.seconds

/**
 * Read access to the events (`notification.event`).
 *
 * Event IDs are given out when the event is inserted, not when it is committed, so an event can
 * become visible after an event with a higher ID. To not skip such events, only events that were
 * recorded at least [READ_DELAY] ago are returned. This assumes that no transaction that records
 * events takes longer than half of it.
 */
interface EventRepository {
    /**
     * Returns up to [limit] events with an ID above [afterId], ordered by ID.
     *
     * The result ends at the first event that is too recent, even if later events are old enough,
     * because events are recorded when their transaction starts and not in ID order.
     */
    context(principal: FlexPrincipal)
    suspend fun getEvents(afterId: Long, limit: Int): Either<RepositoryError, List<Event>>

    /**
     * Returns the ID of the last event before the first one that is too recent to be read, or of
     * the last event if none is too recent, or `0` if there are no events. A consumer that starts
     * from here gets every event that [getEvents] has not returned yet, and no older ones.
     */
    context(principal: FlexPrincipal)
    suspend fun getLatestPosition(): Either<RepositoryError, Long>
}

/** How old an event must be before it is read. */
private val READ_DELAY = 30.seconds

private val logger = KotlinLogging.logger {}

@Single(createdAtStart = true)
class EventRepositoryImpl : EventRepository {

    context(principal: FlexPrincipal)
    override suspend fun getEvents(afterId: Long, limit: Int): Either<RepositoryError, List<Event>> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        """
                        SELECT
                            id,
                            type::text AS type,
                            source_id,
                            subject_id,
                            recorded_at,
                            recorded_by,
                            ARRAY(SELECT jsonb_array_elements_text(data -> 'updated_fields'))::text[] AS updated_fields,
                            recorded_at < now() - (:delay_ms::bigint * interval '1 millisecond') AS old_enough
                        FROM notification.event
                        WHERE id > :after_id
                        ORDER BY id
                        LIMIT :batch_size
                        """,
                        mapOf(
                            "delay_ms" to READ_DELAY.inWholeMilliseconds,
                            "after_id" to afterId,
                            "batch_size" to limit,
                        ),
                    ).query { rs ->
                        Event(
                            id = rs.getLong("id"),
                            type = rs.getString("type"),
                            sourceId = rs.getLong("source_id"),
                            subjectId = rs.getLong("subject_id").takeUnless { rs.wasNull() },
                            recordedAt = rs.getObject("recorded_at", OffsetDateTime::class.java),
                            recordedBy = rs.getLong("recorded_by"),
                            updatedFields = (rs.getArray("updated_fields").array as Array<*>).map { it.toString() },
                        ) to rs.getBoolean("old_enough")
                    }.takeWhile { (_, oldEnough) -> oldEnough }.map { (event, _) -> event }
                }.getOrElse { e ->
                    logger.error(e) { "getEvents failed" }
                    raise(DatabaseError("Failed to read events"))
                }
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun getLatestPosition(): Either<RepositoryError, Long> =
        flexTransaction { conn ->
            either {
                runCatching {
                    // everything before the first event that is too recent, or all events if there is none
                    conn.prepareNamed(
                        """
                        SELECT coalesce(
                            (
                                SELECT min(id) - 1 FROM notification.event
                                WHERE recorded_at >= now() - (:delay_ms::bigint * interval '1 millisecond')
                            ),
                            (SELECT max(id) FROM notification.event),
                            0
                        )
                        """,
                        mapOf("delay_ms" to READ_DELAY.inWholeMilliseconds),
                    ).queryRequiredSingle { rs -> rs.getLong(1) }
                }.getOrElse { e ->
                    logger.error(e) { "getLatestPosition failed" }
                    raise(DatabaseError("Failed to get the latest event position"))
                }
            }
        }
}
