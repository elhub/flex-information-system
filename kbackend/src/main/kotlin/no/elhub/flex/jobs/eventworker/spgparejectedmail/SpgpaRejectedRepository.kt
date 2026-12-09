package no.elhub.flex.jobs.eventworker.spgparejectedmail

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
import java.time.OffsetDateTime

/**
 * One version of an SPG product application.
 *
 * @property recordedAt when the version was recorded
 * @property replacedAt when the next version was recorded, or `null` for the current version
 */
data class SpgpaVersion(
    val status: String,
    val recordedAt: OffsetDateTime,
    val replacedAt: OffsetDateTime?,
    val serviceProviderId: Long,
    val procuringSystemOperatorId: Long,
)

interface SpgpaRejectedRepository {
    /** Returns all versions of the SPG product application, the current one and the ones in the history. */
    context(principal: FlexPrincipal)
    suspend fun getVersions(applicationId: Long): Either<RepositoryError, List<SpgpaVersion>>

    /**
     * Returns the entities with an email address that are members of the party, if the party is active.
     * Members that have turned off email notifications for the party are left out.
     */
    context(principal: FlexPrincipal)
    suspend fun getEmailRecipients(partyId: Long): Either<RepositoryError, List<NoticeRecipient>>
}

private val logger = KotlinLogging.logger {}

@Single(createdAtStart = true)
class SpgpaRejectedRepositoryImpl : SpgpaRejectedRepository {

    context(principal: FlexPrincipal)
    override suspend fun getVersions(applicationId: Long): Either<RepositoryError, List<SpgpaVersion>> =
        flexTransaction { conn ->
            either {
                runCatching {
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

                        SELECT
                            v.status::text AS status,
                            lower(v.record_time_range) AS recorded_at,
                            upper(v.record_time_range) AS replaced_at,
                            spg.service_provider_id,
                            v.procuring_system_operator_id
                        FROM versions AS v
                        INNER JOIN flex.service_providing_group AS spg ON v.service_providing_group_id = spg.id
                        """,
                        mapOf("application_id" to applicationId),
                    ).query { rs ->
                        SpgpaVersion(
                            status = rs.getString("status"),
                            recordedAt = rs.getObject("recorded_at", OffsetDateTime::class.java),
                            replacedAt = rs.getObject("replaced_at", OffsetDateTime::class.java),
                            serviceProviderId = rs.getLong("service_provider_id"),
                            procuringSystemOperatorId = rs.getLong("procuring_system_operator_id"),
                        )
                    }
                }.getOrElse { e ->
                    logger.error(e) { "getVersions failed for application $applicationId" }
                    raise(DatabaseError("Failed to read the versions of SPG product application $applicationId"))
                }
            }
        }

    context(principal: FlexPrincipal)
    override suspend fun getEmailRecipients(partyId: Long): Either<RepositoryError, List<NoticeRecipient>> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        """
                        SELECT DISTINCT e.id, e.name, e.business_id AS email
                        FROM flex.party AS pty
                        INNER JOIN flex.party_membership AS pm ON pty.id = pm.party_id
                        INNER JOIN flex.entity AS e ON pm.entity_id = e.id
                        LEFT JOIN flex.party_membership_setting AS pms ON pms.party_membership_id = pm.id
                        WHERE pty.id = :party_id
                            AND pty.status = 'active'
                            AND e.business_id_type = 'email'
                            AND coalesce(pms.email_notifications_enabled, true)
                        """,
                        mapOf("party_id" to partyId),
                    ).query { rs -> NoticeRecipient(rs.getLong("id"), rs.getString("name"), rs.getString("email")) }
                }.getOrElse { e ->
                    logger.error(e) { "getEmailRecipients failed for party $partyId" }
                    raise(DatabaseError("Failed to read the email recipients of party $partyId"))
                }
            }
        }
}
