package no.elhub.flex.auth.session

import arrow.core.Either
import arrow.core.raise.Raise
import arrow.core.right
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import no.elhub.flex.auth.model.Session
import no.elhub.flex.shared.db.NotFoundError
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.http.AppError
import no.elhub.flex.shared.http.OAuthError
import kotlin.time.Clock

private val logger = KotlinLogging.logger {}

/** The seconds until the session expires, which is the `Max-Age` of the cookies, never negative. */
fun Session.secondsLeft(): Int = (expiresAt - Clock.System.now()).inWholeSeconds.coerceIn(0, Int.MAX_VALUE.toLong()).toInt()

/** Attempts to delete the session of the session cookie of the [call], if there is one. */
suspend fun SessionService.revokeSessionOf(call: ApplicationCall): Either<RepositoryError, Unit> {
    val token = call.sessionToken() ?: return Unit.right()
    return revoke(token)
        .onLeft { e -> logger.error { "could not delete the session: ${e.message}" } }
        .map { }
}

/**
 * Ends the session of the user: deletes (best effort) the session of the session cookie, with all its tokens, and
 * unsets both cookies. Nothing happens to the access tokens that have already been issued: they expire on their own,
 * within minutes.
 *
 * Meant for the handlers that refuse a request because of the session (reuse of a session token) or
 * a session that does not match what the caller presents. It can be called without a session.
 */
suspend fun ApplicationCall.terminateSession(sessionService: SessionService) {
    sessionService.revokeSessionOf(this)
    unsetSessionCookie()
    unsetAccessCookie()
}

/**
 * Requires an active session for the current [call], matching the given [entityId].
 *
 * Raises `invalid_request` when there is no session cookie. When the session has ended, or does not belong
 * to the entity, the session is terminated and `invalid_grant` is raised: the user must log in again.
 */
suspend fun Raise<AppError>.requireActiveSession(call: ApplicationCall, sessionService: SessionService, entityId: Int): Session {
    val token = call.sessionToken() ?: raise(OAuthError("invalid_request", "missing session cookie"))

    val session = sessionService.find(token).fold(
        ifLeft = { e ->
            if (e is NotFoundError) {
                call.terminateSession(sessionService)
                raise(OAuthError("invalid_grant", "the session has ended"))
            }
            logger.error { "could not read the session: ${e.message}" }
            raise(OAuthError("server_error", "could not read the session", HttpStatusCode.InternalServerError))
        },
        ifRight = { it },
    )

    if (session.entityId != entityId.toLong()) {
        logger.warn { "the session token and the access token of the request are of different entities" }
        call.terminateSession(sessionService)
        raise(OAuthError("invalid_grant", "the session does not match the access token"))
    }

    return session
}
