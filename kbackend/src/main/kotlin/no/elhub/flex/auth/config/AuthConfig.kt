package no.elhub.flex.auth.config

import io.ktor.server.config.ApplicationConfig
import io.ktor.server.config.getAs
import kotlinx.serialization.Serializable
import no.elhub.flex.auth.db.MAX_SESSION_DURATION

/** Configuration of the auth package. */
@Serializable
data class AuthConfig(
    /** The HS256 secret used to sign and verify access tokens. */
    val jwtSecret: String,
    /** How long the access tokens issued to the portal at login are valid, in seconds. */
    val portalTokenSeconds: Long = 120,
    /**
     * How long the access tokens issued to API clients by the token endpoint are valid, in
     * seconds.
     */
    val apiTokenSeconds: Long = 600,
    /** How long a session of the portal lasts, in seconds. Refreshing never extends it. */
    val sessionSeconds: Long = 43_200, // 12h
    /**
     * Time window after a session token has been exchanged, during which a concurrent refresh
     * request is told to retry, instead of considering the token as stolen.
     */
    val refreshGraceSeconds: Long = 5,
) {
    init {
        require(sessionSeconds in 1..MAX_SESSION_DURATION.inWholeSeconds) {
            "sessionSeconds must be between 1 and ${MAX_SESSION_DURATION.inWholeSeconds}, but is $sessionSeconds"
        }
    }
}

fun ApplicationConfig.authConfig(): AuthConfig = property("auth").getAs()
