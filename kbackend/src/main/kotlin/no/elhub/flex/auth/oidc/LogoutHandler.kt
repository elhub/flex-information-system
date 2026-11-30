package no.elhub.flex.auth.oidc

import io.ktor.server.application.ApplicationCall
import io.ktor.server.response.respondRedirect
import no.elhub.flex.auth.plugin.requireCallerScope
import no.elhub.flex.auth.scope.Scope
import no.elhub.flex.auth.scope.ScopeVerb
import no.elhub.flex.auth.session.SessionService
import no.elhub.flex.auth.session.terminateSession
import org.koin.core.annotation.Single

private val REQUIRED_SCOPE = Scope(ScopeVerb.Read, "auth:logout")

/**
 * Ends the session (delete all tokens, unset cookies) and redirects to the end session URL of the
 * identity provider.
 *
 * Any session token can end a session, even outdated ones, so that a user whose token has been
 * stolen and used can still end the session with the token they have.
 */
@Single
class LogoutHandler(
    private val oidcProvider: OidcProvider,
    private val sessionService: SessionService,
) {

    suspend fun handle(call: ApplicationCall) {
        if (!call.requireCallerScope(REQUIRED_SCOPE)) return

        call.terminateSession(sessionService)
        call.respondRedirect(oidcProvider.endSessionUrl())
    }
}
