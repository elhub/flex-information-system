package no.elhub.flex.auth.session

import arrow.core.Either
import arrow.core.getOrElse
import arrow.core.raise.Raise
import arrow.core.raise.either
import io.github.oshai.kotlinlogging.KotlinLogging
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.header
import no.elhub.flex.auth.config.AuthConfig
import no.elhub.flex.auth.db.AuthRepository
import no.elhub.flex.auth.model.RefreshResult
import no.elhub.flex.auth.model.UserInfo
import no.elhub.flex.auth.model.dto.generated.models.FlexRole
import no.elhub.flex.auth.model.dto.generated.models.SessionResponse
import no.elhub.flex.auth.plugin.ACCESS_COOKIE_NAME
import no.elhub.flex.auth.scope.Scope
import no.elhub.flex.auth.scope.intersection
import no.elhub.flex.auth.token.AccessToken
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.NoMatchError
import no.elhub.flex.shared.db.NotFoundError
import no.elhub.flex.shared.db.RepositoryError
import no.elhub.flex.shared.http.AppError
import no.elhub.flex.shared.http.OAuthError
import no.elhub.flex.shared.http.respondJson
import org.koin.core.annotation.Single

private val logger = KotlinLogging.logger {}

/**
 * Refreshes the session of a person logged in through the portal: exchanges the session token for a new one,
 * and issues a new access token with exactly the claims of the old one.
 *
 * The request carries two cookies. The session token proves that the session is alive. The access token, which
 * can be expired but must have a valid signature, is what the claims of the new one are taken from. The two must
 * be of the same entity.
 *
 * Every client-caused failure except concurrent refresh ends the session and unsets both cookies,
 * so that the user must log in again.
 */
@Single
class RefreshHandler(
    private val config: AuthConfig,
    private val repository: AuthRepository,
    private val sessionService: SessionService,
) {

    suspend fun handle(call: ApplicationCall) =
        either {
            // a response with tokens must not be cached, see RFC 6749 section 5.1
            call.response.header(HttpHeaders.CacheControl, "no-store")
            call.response.header(HttpHeaders.Pragma, "no-cache")

            val current = call.sessionToken()
                ?: endSession(call, OAuthError("invalid_request", "missing session cookie"))
            val cookie = call.request.cookies[ACCESS_COOKIE_NAME]
                ?: endSession(call, OAuthError("invalid_request", "missing access cookie"))

            // an expired access token is the normal case, but not older than a session can be
            val old = AccessToken.parse(cookie, config.jwtSecret, acceptExpiredForSeconds = config.sessionSeconds)
                .getOrElse { endSession(call, OAuthError("invalid_grant", "invalid access token")) }

            // what the new access token will copy from the old one must still be true/adjusted
            val info = checkIdentity(call, old)

            val result = sessionService.refresh(current)
                .mapLeft { e ->
                    logger.error { "could not refresh the session: ${e.message}" }
                    serverError("could not refresh the session")
                }
                .bind()

            val refreshed =
                when (result) {
                    is RefreshResult.Refreshed -> result

                    is RefreshResult.Unknown -> {
                        endSession(call, OAuthError("invalid_grant", "invalid session token"))
                    }

                    // a refresh by another request is on its way, the cookies will change
                    is RefreshResult.RecentlyUsed -> {
                        call.response.header(HttpHeaders.RetryAfter, "1")
                        raise(
                            OAuthError(
                                "temporarily_unavailable",
                                "the session is being refreshed, retry",
                                HttpStatusCode.Conflict
                            )
                        )
                    }

                    // the session has been deleted, the user who has copied the token cannot use it
                    is RefreshResult.Reused -> {
                        logger.warn { "a used session token was presented, the session of entity ${result.session.entityId} has been ended" }
                        endSession(call, OAuthError("invalid_grant", "invalid session token"))
                    }
                }

            if (refreshed.session.entityId != old.entityId.toLong()) {
                logger.warn { "the session token and the access token of a refresh are of different entities" }
                endSession(
                    call,
                    OAuthError("invalid_grant", "the session does not match the access token")
                )
            }

            // the new token cannot outlive the session
            val expiry = minOf(
                AccessToken.newExpiryUnixSeconds(config.portalTokenSeconds),
                refreshed.session.expiresAt.epochSeconds
            )
            val new = old.copy(expiryUnixSeconds = expiry, scope = info.scope)

            call.setSessionCookie(refreshed.token, refreshed.session.secondsLeft())
            call.setAccessCookie(new.sign(config.jwtSecret), refreshed.session.secondsLeft())

            SessionResponse(
                entityId = new.entityId,
                entityName = info.entityName,
                exp = new.expiryUnixSeconds.toInt(),
                partyId = new.partyId.takeIf { it != 0 },
                partyName = info.partyName?.takeIf { it.isNotEmpty() },
                role = FlexRole.fromValue(new.role) ?: raise(serverError("invalid role in session")),
            )
        }.respondJson(call)

    /**
     * Checks in the database that the identity of the [token] still exists, and that the entity can still assume
     * the party of the token. Ends the session otherwise: the new token copies the claims of the old one, so a
     * party that the entity has lost would else stay usable until the session ends.
     *
     * The scopes of the new token are those of the old one, limited to what the membership of the entity allows now,
     * like when the party is assumed. They never grow: a membership that got wider scopes does not widen the
     * session. A membership that no longer covers any of them ends the session.
     */
    private suspend fun Raise<AppError>.checkIdentity(call: ApplicationCall, token: AccessToken): CheckedIdentity {
        val info = with(FlexPrincipal(token.role, token.externalId)) { repository.currentUserInfo() }
            .getOrElse { e ->
                logger.warn { "could not get the identity while refreshing: ${e.message}" }
                if (e is NotFoundError) {
                    endSession(call, OAuthError("invalid_grant", "invalid access token"))
                }
                raise(serverError("could not read the identity"))
            }

        // an entity without a party has the scopes it was given at login, which no membership changes
        if (token.partyId == 0) return CheckedIdentity(info, token.scope)

        // the principal is of the entity, whichever party the identity is of
        val assumed = with(FlexPrincipal("flex_entity", token.externalId)) {
            repository.assumeParty(token.partyId.toLong())
        }
            .getOrElse { e ->
                logger.info { "the entity cannot assume the party any longer after refresh: ${e.message}" }
                if (e is NoMatchError) {
                    endSession(call, OAuthError("invalid_grant", "the party cannot be assumed any longer"))
                }
                raise(serverError("could not check the party"))
            }

        val scope = token.scope.intersection(assumed.partyScopes())
        if (scope.isEmpty()) {
            logger.info { "the membership of the entity does not cover any scope of the session after refresh" }
            endSession(call, OAuthError("invalid_grant", "the party cannot be assumed any longer"))
        }

        return CheckedIdentity(info, scope)
    }

    /** Ends the session of the request and unsets the cookies, then fails with [error]. */
    private suspend fun Raise<AppError>.endSession(call: ApplicationCall, error: OAuthError): Nothing {
        call.terminateSession(sessionService)
        raise(error)
    }
}

/** The identity of a refreshed session, and the scopes that its new access token gets. */
private class CheckedIdentity(info: UserInfo, val scope: List<Scope>) {
    val entityName: String = info.entityName
    val partyName: String? = info.partyName
}

private fun serverError(description: String) =
    OAuthError("server_error", description, HttpStatusCode.InternalServerError)
