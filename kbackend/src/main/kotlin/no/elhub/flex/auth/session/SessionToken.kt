package no.elhub.flex.auth.session

import java.security.MessageDigest
import java.security.SecureRandom
import java.util.Base64

/**
 * An opaque session token: 256 random bits, encoded in URL-safe base64 without padding.
 *
 * Use [generate] for a new token and [parse] for one read from a request.
 */
@JvmInline
value class SessionToken private constructor(val value: String) {

    /** The SHA-256 hash of the token (32 bytes), which is what is stored in `auth.token`. */
    fun hash(): ByteArray = MessageDigest.getInstance("SHA-256")
        .digest(value.toByteArray(Charsets.UTF_8))

    /** Keep full tokens out of the logs, but still allow tracking them by their last characters. */
    override fun toString(): String = "SessionToken(...${value.takeLast(5)})"

    companion object {
        private const val TOKEN_BYTES = 32

        /** Number of characters of 32 bytes in base64 without padding. */
        private const val TOKEN_LENGTH = 43

        private val FORMAT = Regex("^[A-Za-z0-9_-]{$TOKEN_LENGTH}$")

        private val random = SecureRandom()
        private val encoder = Base64.getUrlEncoder().withoutPadding()

        /** Generates a new random token. */
        fun generate(): SessionToken {
            val bytes = ByteArray(TOKEN_BYTES).also { random.nextBytes(it) }
            return SessionToken(encoder.encodeToString(bytes))
        }

        /**
         * The token with the given value, or `null` if [raw] is missing or does not have the
         * format of a token.
         */
        fun parse(raw: String?): SessionToken? =
            raw?.takeIf { FORMAT.matches(it) }?.let { SessionToken(it) }
    }
}
