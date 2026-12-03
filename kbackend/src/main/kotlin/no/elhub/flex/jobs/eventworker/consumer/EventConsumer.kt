package no.elhub.flex.jobs.eventworker.consumer

import arrow.core.Either
import no.elhub.flex.shared.auth.FlexPrincipal
import java.time.OffsetDateTime

/**
 * An event from the `notification.event` outbox.
 *
 * @property type the reverse DNS style type, e.g. `no.elhub.flex.controllable_unit.create`
 * @property sourceId the ID of the resource the event is about
 * @property subjectId the ID of the resource impacted, when the source is not the one that changed
 * @property recordedAt when the event was recorded
 * @property recordedBy the identity that caused the event
 * @property updatedFields the names of the fields that an update event changed, empty for other events
 */
data class Event(
    val id: Long,
    val type: String,
    val sourceId: Long,
    val subjectId: Long?,
    val recordedAt: OffsetDateTime,
    val recordedBy: Long,
    val updatedFields: List<String> = emptyList(),
)

/** Where a consumer that has not run before starts reading the event log. */
enum class StartFrom {
    /** Only events recorded after the consumer is first started. */
    LATEST,

    /** All events there are. */
    EARLIEST,
}

/** The reason why a consumer could not handle an event. */
data class ConsumerError(val message: String)

/**
 * Something that acts on events, e.g. creating notifications or sending mail.
 *
 * Every consumer has its own position in the event log, so consumers do not affect each other.
 * The position is kept by the event worker and is hidden from the consumer. The worker gives the
 * consumer the events one by one, in order, and moves the position after [handle] succeeds. A
 * failing event is retried until it succeeds, which blocks the consumer.
 *
 * Delivery is at-least-once, so [handle] must be idempotent: the same event can be given again
 * after a crash or a restart. The event ID can be used as an idempotency key.
 */
interface EventConsumer {
    /** Identifies the consumer and its position, so it must never change. */
    val name: String

    /** Where to start when the consumer has no position yet. */
    val startFrom: StartFrom get() = StartFrom.LATEST

    /** Cheap filter without side effects. Events that are not handled still move the position. */
    fun handles(event: Event): Boolean = true

    context(principal: FlexPrincipal)
    suspend fun handle(event: Event): Either<ConsumerError, Unit>
}
