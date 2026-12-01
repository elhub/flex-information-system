package no.elhub.flex.jobs.eventworker.spgparejectedmail

import arrow.core.Either
import arrow.core.raise.either
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import no.elhub.flex.jobs.eventworker.PartyRepository
import no.elhub.flex.jobs.eventworker.consumer.ConsumerError
import no.elhub.flex.jobs.eventworker.consumer.Event
import no.elhub.flex.jobs.eventworker.consumer.EventConsumer
import no.elhub.flex.jobs.sendnoticemail.NoticeRecipient
import no.elhub.flex.jobs.sendnoticemail.email.MailClient
import no.elhub.flex.jobs.sendnoticemail.email.MailTemplate
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.RepositoryError
import org.koin.core.annotation.Single
import java.time.OffsetDateTime

private const val SPGPA_UPDATE = "no.elhub.flex.service_providing_group_product_application.update"
private const val REJECTED = "rejected"
private const val STATUS = "status"

private val logger = KotlinLogging.logger {}

/**
 * Mails the members of the service provider when the procuring system operator rejects one of its SPG
 * product applications.
 *
 * Only updates that changed the status are of interest. Several updates in one transaction share a
 * version in the history, so an update of other fields could not be told from the rejection otherwise.
 * The recipients are the members of the service provider at the time of the event.
 *
 * Sending mail is fire and forget, like the other mails: a mail that cannot be sent is logged and the
 * event counts as handled. A crash between sending and moving the position can send the mails of an event
 * twice, which is accepted.
 */
@Single(createdAtStart = true)
class SpgpaRejectedMailConsumer(
    private val repository: SpgpaRejectedRepository,
    private val partyRepository: PartyRepository,
    private val mailClient: MailClient,
) : EventConsumer {

    override val name = "spgpa-rejected-mail"

    override fun handles(event: Event) = event.type == SPGPA_UPDATE && event.subjectId != null && STATUS in event.updatedFields

    context(principal: FlexPrincipal)
    override suspend fun handle(event: Event): Either<ConsumerError, Unit> =
        either<RepositoryError, Unit> {
            val versions = repository.getVersions(requireNotNull(event.subjectId)).bind()

            // only an update that made the application rejected is of interest
            val recorded = versions.recordedAt(event.recordedAt)
            if (recorded == null) {
                logger.warn { "No version of application ${event.subjectId} recorded at ${event.recordedAt} for event ${event.id}" }
                return@either
            }
            val rejection = recorded.takeIf { it.status == REJECTED } ?: return@either
            val previous = versions.endingAt(rejection.validFrom) ?: return@either
            if (previous.status == REJECTED) return@either

            // and only if it was the procuring system operator that rejected it
            val author = partyRepository.partyOfIdentity(event.recordedBy).bind()
            if (author != rejection.procuringSystemOperatorId) return@either

            val recipients = repository.getEmailRecipients(rejection.serviceProviderId, event.recordedAt).bind()
            if (recipients.isEmpty()) {
                logger.info {
                    "No mail recipients in service provider ${rejection.serviceProviderId} for event ${event.id}"
                }
            }
            recipients.forEach { send(it, event) }
        }.mapLeft { ConsumerError(it.message) }

    /** The version that was recorded by the transaction of the event, which has the same start time. */
    private fun List<SpgpaVersion>.recordedAt(time: OffsetDateTime) =
        firstOrNull { it.validFrom.toInstant() == time.toInstant() }

    /** The version that the version starting at [time] replaced. */
    private fun List<SpgpaVersion>.endingAt(time: OffsetDateTime) =
        firstOrNull { it.validTo?.toInstant() == time.toInstant() }

    private suspend fun send(recipient: NoticeRecipient, event: Event) {
        try {
            mailClient.send(
                MailTemplate.SPGPA_REJECTED.render(to = recipient.email, variables = mapOf("userName" to recipient.name)),
            )
            logger.info { "Mailed entity ${recipient.entityId} of event ${event.id}" }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            logger.error(e) { "Failed to mail entity ${recipient.entityId} of event ${event.id}" }
        }
    }
}
