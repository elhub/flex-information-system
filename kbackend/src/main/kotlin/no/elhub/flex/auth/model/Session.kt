package no.elhub.flex.auth.model

import no.elhub.flex.auth.session.SessionToken
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Instant

/**
 * A session of an entity, created at login.
 *
 * @property id the identifier of the session, which is not a secret
 * @property entityId the entity that logged in
 * @property expiresAt the absolute end of the session, which refreshing never extends
 */
data class Session(
    val id: UUID,
    val entityId: Long,
    val expiresAt: Instant,
)

/**
 * Information about a stored session token.
 *
 * @property sessionId the session the token belongs to
 * @property usedAgo how long ago the token was exchanged for a new one, or `null` if it has not been used.
 *   Measured by the database, so that only its clock is involved.
 */
data class StoredTokenInfo(
    val sessionId: UUID,
    val usedAgo: Duration?,
)

/** The outcome of exchanging a session token for a new one. */
sealed interface RefreshResult {
    /** The token was exchanged: the new [token] is stored in the [session], and is what the user is handed. */
    data class Refreshed(val session: Session, val token: SessionToken) : RefreshResult

    /** The token is unknown, expired, or its session has ended. */
    data object Unknown : RefreshResult

    /** The token was used a moment ago, probably by a concurrent refresh. Nothing has changed. */
    data object RecentlyUsed : RefreshResult

    /** The token was used earlier, so it has been copied. The [session] has been deleted. */
    data class Reused(val session: Session) : RefreshResult
}
