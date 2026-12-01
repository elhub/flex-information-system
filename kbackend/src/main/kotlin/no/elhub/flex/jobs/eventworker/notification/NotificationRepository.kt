package no.elhub.flex.jobs.eventworker.notification

import arrow.core.Either
import arrow.core.raise.either
import io.github.oshai.kotlinlogging.KotlinLogging
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.db.createBigintArray
import no.elhub.flex.shared.db.prepareNamed
import org.koin.core.annotation.Single

/** Access to the notifications generated from events. */
interface NotificationRepository {
    /**
     * Creates a notification of the event for each party. Existing notifications are left as they
     * are.
     */
    context(principal: FlexPrincipal)
    suspend fun notifyMany(eventId: Long, partyIds: List<Long>): Either<RepositoryError, Unit>

    /**
     * Marks the event as processed.
     *
     * The flag is only kept up to date for as long as the `processed` column exists. Remove this
     * together with the column.
     */
    context(principal: FlexPrincipal)
    suspend fun markEventProcessed(eventId: Long): Either<RepositoryError, Unit>
}

private val logger = KotlinLogging.logger {}

@Single(createdAtStart = true)
class NotificationRepositoryImpl : NotificationRepository {

    context(principal: FlexPrincipal)
    override suspend fun notifyMany(eventId: Long, partyIds: List<Long>): Either<RepositoryError, Unit> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        """
                        INSERT INTO api.notification (event_id, party_id)
                        SELECT :event_id, unnest(:party_ids::bigint[])
                        ON CONFLICT DO NOTHING
                        """,
                        mapOf(
                            "event_id" to eventId,
                            "party_ids" to conn.createBigintArray(partyIds),
                        ),
                    ).use { it.executeUpdate() }
                    Unit
                }.getOrElse { e ->
                    logger.error(e) { "notifyMany failed" }
                    raise(DatabaseError("Failed to create the notifications of event $eventId"))
                }
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun markEventProcessed(eventId: Long): Either<RepositoryError, Unit> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        "UPDATE notification.event SET processed = true WHERE id = :event_id",
                        mapOf("event_id" to eventId),
                    ).use { it.executeUpdate() }
                    Unit
                }.getOrElse { e ->
                    logger.error(e) { "markEventProcessed failed" }
                    raise(DatabaseError("Failed to mark event $eventId as processed"))
                }
            }
        }
}
