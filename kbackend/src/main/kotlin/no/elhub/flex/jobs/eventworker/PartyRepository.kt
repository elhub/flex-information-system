package no.elhub.flex.jobs.eventworker

import arrow.core.Either
import arrow.core.raise.either
import io.github.oshai.kotlinlogging.KotlinLogging
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.queryRequiredSingle
import org.koin.core.annotation.Single

/** Access to the parties, for the event consumers. */
interface PartyRepository {
    /** Returns the party of the [identityId], or `0` if it is not a party member, or the system. */
    context(principal: FlexPrincipal)
    suspend fun partyOfIdentity(identityId: Long): Either<RepositoryError, Long>
}

private val logger = KotlinLogging.logger {}

@Single(createdAtStart = true)
class PartyRepositoryImpl : PartyRepository {

    context(principal: FlexPrincipal)
    override suspend fun partyOfIdentity(identityId: Long): Either<RepositoryError, Long> =
        flexTransaction { conn ->
            either {
                runCatching {
                    conn.prepareNamed(
                        "SELECT coalesce(auth.party_of_identity(:identity_id), 0)",
                        mapOf("identity_id" to identityId),
                    ).queryRequiredSingle { rs -> rs.getLong(1) }
                }.getOrElse { e ->
                    logger.error(e) { "partyOfIdentity failed" }
                    raise(DatabaseError("Failed to get the party of identity $identityId"))
                }
            }
        }
}
