package no.elhub.flex.auth.session

import arrow.core.Either
import arrow.core.raise.Raise
import arrow.core.raise.either
import no.elhub.flex.auth.config.AuthConfig
import no.elhub.flex.auth.db.SessionRepository
import no.elhub.flex.auth.model.RefreshResult
import no.elhub.flex.auth.model.Session
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.NotFoundError
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.db.orNullIfNotFound
import org.koin.core.annotation.Single
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Duration.Companion.seconds

/** Service managing the sessions of people logging in through the portal, and the underlying session tokens. */
interface SessionService {

    /** Creates a session of the entity, which lasts [AuthConfig.sessionSeconds], with its first token. */
    suspend fun create(entityId: Long): Either<RepositoryError, Pair<Session, SessionToken>>

    /**
     * Finds the session of [token], whether the token has been used or not.
     *
     * Returns [NotFoundError] when the token is unknown or expired.
     */
    suspend fun find(token: SessionToken): Either<RepositoryError, Session>

    /**
     * Exchanges [current] for a new token, stored in the same session with the same expiry.
     *
     * A token used less than [AuthConfig.refreshGraceSeconds] ago gives [RefreshResult.RecentlyUsed] and nothing
     * changes. A token that was used earlier gives [RefreshResult.Reused], and the session is revoked. Concurrent
     * calls with the same token give one [RefreshResult.Refreshed], the others [RefreshResult.RecentlyUsed].
     */
    suspend fun refresh(current: SessionToken): Either<RepositoryError, RefreshResult>

    /**
     * Ends the session of [token], with all its tokens, old and new. Whichever token of the session is given,
     * even a used one.
     *
     * Returns whether a session was ended: `false` when the token is unknown or expired.
     */
    suspend fun revoke(token: SessionToken): Either<RepositoryError, Boolean>
}

@Single
class SessionServiceImpl(
    private val repository: SessionRepository,
    private val config: AuthConfig,
) : SessionService {

    override suspend fun create(entityId: Long): Either<RepositoryError, Pair<Session, SessionToken>> {
        val token = SessionToken.generate()
        val expiresAt = Clock.System.now() + config.sessionSeconds.seconds

        return with(FlexPrincipal.internalAuth) {
            flexTransaction {
                either {
                    val session = repository.insertSession(entityId, expiresAt).bind()
                    repository.insertToken(session.id, token, session.expiresAt).bind()
                    session to token
                }
            }
        }
    }

    override suspend fun find(token: SessionToken): Either<RepositoryError, Session> =
        with(FlexPrincipal.internalAuth) { repository.findSessionOfToken(token) }

    override suspend fun refresh(current: SessionToken): Either<RepositoryError, RefreshResult> =
        with(FlexPrincipal.internalAuth) {
            flexTransaction {
                either {
                    val stored = repository.findToken(current).orNullIfNotFound().bind()
                    val usedAgo = stored?.usedAgo

                    when {
                        stored == null -> RefreshResult.Unknown

                        usedAgo == null -> exchange(stored.sessionId, current)

                        // probably a concurrent refresh, the winner has set the new token
                        usedAgo < config.refreshGraceSeconds.seconds -> RefreshResult.RecentlyUsed

                        // the token has been stolen
                        else -> repository.deleteSession(stored.sessionId).orNullIfNotFound().bind()
                            ?.let { RefreshResult.Reused(it) }
                            ?: RefreshResult.Unknown
                    }
                }
            }
        }

    override suspend fun revoke(token: SessionToken): Either<RepositoryError, Boolean> =
        with(FlexPrincipal.internalAuth) { repository.deleteSessionOfToken(token) }

    /**
     * Claims the unused [current] token and stores a new one in its session.
     *
     * The session is locked first, as a deletion of the session does, so that a concurrent logout and
     * refresh cannot deadlock. A session that is gone gives [RefreshResult.Unknown].
     */
    context(principal: FlexPrincipal)
    private suspend fun Raise<RepositoryError>.exchange(sessionId: UUID, current: SessionToken): RefreshResult {
        val session = repository.lockSession(sessionId).orNullIfNotFound().bind() ?: return RefreshResult.Unknown

        // another refresh claimed the token between the lookup and the call to [exchange], in [refresh] above
        if (!repository.claimToken(current).bind()) return RefreshResult.RecentlyUsed

        val next = SessionToken.generate()
        repository.insertToken(session.id, next, session.expiresAt).bind()
        return RefreshResult.Refreshed(session, next)
    }
}
