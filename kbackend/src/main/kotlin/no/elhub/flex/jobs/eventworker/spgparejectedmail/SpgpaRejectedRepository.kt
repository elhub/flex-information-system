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
 * @property validFrom when the version was recorded
 * @property validTo when the next version was recorded, or `null` for the current version
 */
data class SpgpaVersion(
    val status: String,
    val validFrom: OffsetDateTime,
    val validTo: OffsetDateTime?,
    val serviceProviderId: Long,
    val procuringSystemOperatorId: Long,
)

interface SpgpaRejectedRepository {
    /** Returns all versions of the SPG product application, the current one and the ones in the history. */
    context(principal: FlexPrincipal)
    suspend fun getVersions(applicationId: Long): Either<RepositoryError, List<SpgpaVersion>>

    /**
     * Returns the entities with an email address that were members of the party at [memberAt], if the
     * party was active then.
     */
    context(principal: FlexPrincipal)
    suspend fun getEmailRecipients(partyId: Long, memberAt: OffsetDateTime): Either<RepositoryError, List<NoticeRecipient>>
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
                            lower(v.record_time_range) AS valid_from,
                            upper(v.record_time_range) AS valid_to,
                            spg.service_provider_id,
                            v.procuring_system_operator_id
                        FROM versions AS v
                        INNER JOIN flex.service_providing_group AS spg ON v.service_providing_group_id = spg.id
                        """,
                        mapOf("application_id" to applicationId),
                    ).query { rs ->
                        SpgpaVersion(
                            status = rs.getString("status"),
                            validFrom = rs.getObject("valid_from", OffsetDateTime::class.java),
                            validTo = rs.getObject("valid_to", OffsetDateTime::class.java),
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
    override suspend fun getEmailRecipients(
        partyId: Long,
        memberAt: OffsetDateTime,
    ): Either<RepositoryError, List<NoticeRecipient>> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        """
                        WITH party_versions AS (
                            SELECT status, record_time_range FROM flex.party WHERE id = :party_id
                            UNION ALL
                            SELECT status, record_time_range FROM flex.party_history WHERE id = :party_id
                        ),

                        memberships AS (
                            SELECT entity_id, record_time_range FROM flex.party_membership WHERE party_id = :party_id
                            UNION ALL
                            SELECT entity_id, record_time_range FROM flex.party_membership_history
                            WHERE party_id = :party_id
                        )

                        SELECT DISTINCT e.id, e.name, e.business_id AS email
                        FROM party_versions AS pv
                        CROSS JOIN memberships AS m
                        INNER JOIN flex.entity AS e ON m.entity_id = e.id
                        WHERE pv.status = 'active'
                            AND pv.record_time_range @> :member_at::timestamptz
                            AND m.record_time_range @> :member_at::timestamptz
                            AND e.business_id_type = 'email'
                        """,
                        mapOf("party_id" to partyId, "member_at" to memberAt),
                    ).query { rs -> NoticeRecipient(rs.getLong("id"), rs.getString("name"), rs.getString("email")) }
                }.getOrElse { e ->
                    logger.error(e) { "getEmailRecipients failed for party $partyId" }
                    raise(DatabaseError("Failed to read the email recipients of party $partyId"))
                }
            }
        }
}
