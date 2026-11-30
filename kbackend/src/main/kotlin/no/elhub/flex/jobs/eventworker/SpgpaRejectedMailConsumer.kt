package no.elhub.flex.jobs.eventworker

import arrow.core.Either
import io.github.oshai.kotlinlogging.KotlinLogging
import kotlinx.coroutines.CancellationException
import no.elhub.flex.jobs.sendnoticemail.email.MailClient
import no.elhub.flex.jobs.sendnoticemail.email.MailTemplate
import no.elhub.flex.shared.auth.FlexPrincipal
import org.koin.core.annotation.Single

private const val SPGPA_UPDATE = "no.elhub.flex.service_providing_group_product_application.update"

private val logger = KotlinLogging.logger {}

/**
 * Mails the members of the service provider when the procuring system operator rejects one of its SPG
 * product applications.
 *
 * Sending mail is fire and forget, like the other mails: a mail that cannot be sent is logged and the
 * event counts as handled. A crash between sending and moving the position can send the mails of an event
 * twice, which is accepted.
 */
@Single(createdAtStart = true)
class SpgpaRejectedMailConsumer(
    private val recipientRepository: SpgpaRejectedRecipientRepository,
    private val mailClient: MailClient,
) : EventConsumer {

    override val name = "spgpa-rejected-mail"

    override fun handles(event: Event) = event.type == SPGPA_UPDATE && event.subjectId != null

    context(principal: FlexPrincipal)
    override suspend fun handle(event: Event): Either<ConsumerError, Unit> =
        recipientRepository.getRecipients(event)
            .mapLeft { ConsumerError(it.message) }
            .map { recipients ->
                if (recipients.isNotEmpty()) logger.info { "Mailing ${recipients.size} recipient(s) of event ${event.id}" }
                recipients.forEach { recipient ->
                    try {
                        mailClient.send(
                            MailTemplate.SPGPA_REJECTED.render(
                                to = recipient.email,
                                variables = mapOf("userName" to recipient.name),
                            ),
                        )
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: Exception) {
                        logger.error(e) { "Failed to mail entity ${recipient.entityId} of event ${event.id}" }
                    }
                }
            }
}
