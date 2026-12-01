package no.elhub.flex.jobs.eventworker.notification

import arrow.core.Either
import arrow.core.raise.Raise
import arrow.core.raise.either
import io.github.oshai.kotlinlogging.KotlinLogging
import no.elhub.flex.jobs.eventworker.PartyRepository
import no.elhub.flex.jobs.eventworker.consumer.ConsumerError
import no.elhub.flex.jobs.eventworker.consumer.Event
import no.elhub.flex.jobs.eventworker.consumer.EventConsumer
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.RepositoryError
import org.koin.core.annotation.Single

private val logger = KotlinLogging.logger {}

/**
 * Creates the notifications of an event, one for each party that should know about it.
 *
 * Creating a notification again has no effect, so handling an event more than once is safe.
 * Every event is marked as processed once it has been handled, also the ones without notifications.
 */
@Single(createdAtStart = true)
class NotificationConsumer(
    private val notificationRepository: NotificationRepository,
    private val partyRepository: PartyRepository,
    private val recipientRepository: NotificationRecipientRepository,
) : EventConsumer {

    override val name = "notification"

    private val notifiedTypes = RecipientQueries.eventTypes

    context(principal: FlexPrincipal)
    override suspend fun handle(event: Event): Either<ConsumerError, Unit> =
        either<RepositoryError, Unit> {
            logger.debug { "Handling event ${event.id} of type ${event.type}" }
            if (event.type in notifiedTypes) notify(event)
            notificationRepository.markEventProcessed(event.id).bind()
        }.mapLeft { ConsumerError(it.message) }

    context(principal: FlexPrincipal)
    private suspend fun Raise<RepositoryError>.notify(event: Event) {
        val authorParty = partyRepository.partyOfIdentity(event.recordedBy).bind()
        // the party that caused the event does not get a notification of it
        val recipients = recipientRepository.getRecipients(event).bind().distinct().filter { it != authorParty }

        if (recipients.isEmpty()) {
            logger.debug { "No party to notify of event ${event.id}" }
        } else {
            notificationRepository.notifyMany(event.id, recipients).bind()
            logger.info { "Notified ${recipients.size} party(ies) of event ${event.id}" }
        }
    }
}
