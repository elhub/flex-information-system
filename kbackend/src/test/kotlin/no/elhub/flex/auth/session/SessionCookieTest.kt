package no.elhub.flex.auth.session

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe

class SessionCookieTest : FunSpec({

    test("the session cookie carries the token, for the whole site, and is not readable by scripts") {
        val token = SessionToken.generate()

        val cookie = sessionCookie(token, 43200)

        cookie.name shouldBe "__Host-flex_session"
        cookie.value shouldBe token.value
        cookie.maxAge shouldBe 43200
        cookie.path shouldBe "/"
        cookie.domain shouldBe null
        cookie.secure shouldBe true
        cookie.httpOnly shouldBe true
        cookie.extensions["SameSite"] shouldBe "Strict"
    }

    test("the expired session cookie has the same name and scope, so that the browser replaces the session cookie") {
        val cookie = expiredSessionCookie()

        cookie.name shouldBe "__Host-flex_session"
        cookie.maxAge shouldBe 0
        cookie.path shouldBe "/"
        cookie.domain shouldBe null
        cookie.secure shouldBe true
        SessionToken.parse(cookie.value) shouldBe null
    }
})
