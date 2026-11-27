package no.elhub.flex.auth.model

import java.util.UUID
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

/** The outcome of exchanging a session token for a new one. */
sealed interface RefreshResult {
    /** The token was exchanged: the new token is stored in the [session]. */
    data class Refreshed(val session: Session) : RefreshResult

    /** The token is unknown, expired, or its session has ended. */
    data object Unknown : RefreshResult

    /** The token was used a moment ago, probably by a concurrent refresh. Nothing has changed. */
    data object RecentlyUsed : RefreshResult

    /** The token was used earlier, so it has been copied. The [session] has been deleted. */
    data class Reused(val session: Session) : RefreshResult
}
