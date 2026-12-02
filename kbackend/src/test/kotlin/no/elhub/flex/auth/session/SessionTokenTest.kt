package no.elhub.flex.auth.session

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.string.shouldHaveLength
import io.kotest.matchers.string.shouldMatch
import io.kotest.matchers.string.shouldNotContain
import java.security.MessageDigest

class SessionTokenTest : FunSpec({

    test("a generated token has 256 bits, in URL-safe base64 without padding") {
        val token = SessionToken.generate()

        token.value shouldHaveLength 43
        token.value shouldMatch Regex("[A-Za-z0-9_-]{43}")
    }

    test("generated tokens are different") {
        List(1000) { SessionToken.generate().value }.toSet() shouldHaveSize 1000
    }

    test("a generated token is read back by parse") {
        val token = SessionToken.generate()

        SessionToken.parse(token.value) shouldBe token
    }

    test("what does not have the format of a token is not parsed") {
        val valid = SessionToken.generate().value

        SessionToken.parse(null) shouldBe null
        SessionToken.parse("") shouldBe null
        SessionToken.parse(valid.dropLast(1)) shouldBe null
        SessionToken.parse(valid + "a") shouldBe null
        SessionToken.parse(valid.dropLast(1) + "=") shouldBe null
        SessionToken.parse(valid.dropLast(1) + "+") shouldBe null
        SessionToken.parse(valid.dropLast(1) + " ") shouldBe null
        SessionToken.parse("not.a.session") shouldBe null
    }

    test("the hash is the SHA-256 of the token, 32 bytes, and the same every time") {
        val token = SessionToken.generate()

        token.hash().size shouldBe 32
        token.hash().toList() shouldBe MessageDigest.getInstance("SHA-256").digest(token.value.toByteArray()).toList()
        token.hash().toList() shouldBe token.hash().toList()
    }

    test("different tokens have different hashes") {
        SessionToken.generate().hash().toList() shouldNotBe SessionToken.generate().hash().toList()
    }

    test("only the last 5 characters of the token are printed") {
        val token = SessionToken.generate()

        "$token" shouldBe "SessionToken(...${token.value.takeLast(5)})"
        "$token" shouldNotContain token.value
        "$token" shouldNotContain token.value.take(10)
    }
})
