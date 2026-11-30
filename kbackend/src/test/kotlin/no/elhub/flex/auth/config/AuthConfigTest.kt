package no.elhub.flex.auth.config

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import no.elhub.flex.auth.db.MAX_SESSION_DURATION

class AuthConfigTest : FunSpec({
    test("a session lasts at least a second, and at most as long as the partitions of the tokens allow") {
        AuthConfig("secret", sessionSeconds = 1).sessionSeconds shouldBe 1
        AuthConfig("secret", sessionSeconds = MAX_SESSION_DURATION.inWholeSeconds).sessionSeconds shouldBe 86_400

        shouldThrow<IllegalArgumentException> { AuthConfig("secret", sessionSeconds = 0) }
        shouldThrow<IllegalArgumentException> { AuthConfig("secret", sessionSeconds = MAX_SESSION_DURATION.inWholeSeconds + 1) }
    }
})
