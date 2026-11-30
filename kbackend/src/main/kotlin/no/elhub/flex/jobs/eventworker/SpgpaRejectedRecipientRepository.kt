package no.elhub.flex.jobs.eventworker

import arrow.core.Either
import arrow.core.raise.either
import io.github.oshai.kotlinlogging.KotlinLogging
import no.elhub.flex.jobs.sendnoticemail.NoticeRecipient
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.query
import org.koin.core.annotation.Single

interface SpgpaRejectedRecipientRepository {
    /**
     * Returns the distinct email entities of the service provider of the SPG product application that the
     * [event] is about, if the event is the procuring system operator rejecting it. Returns nothing for any
     * other change of the application.
     */
    context(principal: FlexPrincipal)
    suspend fun getRecipients(event: Event): Either<RepositoryError, List<NoticeRecipient>>
}

private val logger = KotlinLogging.logger {}

@Single(createdAtStart = true)
class SpgpaRejectedRecipientRepositoryImpl : SpgpaRejectedRecipientRepository {

    context(principal: FlexPrincipal)
    override suspend fun getRecipients(event: Event): Either<RepositoryError, List<NoticeRecipient>> =
        flexTransaction { conn ->
            either {
                runCatching {
                    // the version the event is about is the one that starts when the event was recorded, and it
                    // is in the history if the application has changed again since
                    conn.prepareNamed(
                        """
                        WITH versions AS (
                            SELECT status, record_time_range, service_providing_group_id, procuring_system_operator_id
                            FROM flex.service_providing_group_product_application
                            WHERE id = :application_id
                            UNION ALL
                            SELECT status, record_time_range, service_providing_group_id, procuring_system_operator_id
                            FROM flex.service_providing_group_product_application_history
                            WHERE id = :application_id
                        )

                        SELECT DISTINCT e.id, e.name, e.business_id AS email
                        FROM versions AS v
                        INNER JOIN flex.service_providing_group AS spg ON v.service_providing_group_id = spg.id
                        INNER JOIN flex.party AS pty ON spg.service_provider_id = pty.id
                        INNER JOIN flex.party_membership AS pm ON pty.id = pm.party_id
                        INNER JOIN flex.entity AS e ON pm.entity_id = e.id
                        WHERE lower(v.record_time_range) = :recorded_at::timestamptz
                            AND v.status = 'rejected'
                            AND auth.party_of_identity(:recorded_by) = v.procuring_system_operator_id
                            AND EXISTS (
                                SELECT 1 FROM versions AS previous
                                WHERE previous.status <> 'rejected'
                                    AND upper(previous.record_time_range) = lower(v.record_time_range)
                            )
                            AND pty.status = 'active'
                            AND e.business_id_type = 'email'
                        """,
                        mapOf(
                            "application_id" to event.subjectId,
                            "recorded_at" to event.recordedAt,
                            "recorded_by" to event.recordedBy,
                        ),
                    ).query { rs -> NoticeRecipient(rs.getLong("id"), rs.getString("name"), rs.getString("email")) }
                }.getOrElse { e ->
                    logger.error(e) { "getRecipients failed for event ${event.id}" }
                    raise(DatabaseError("Failed to read the recipients of event ${event.id}"))
                }
            }
        }
}
