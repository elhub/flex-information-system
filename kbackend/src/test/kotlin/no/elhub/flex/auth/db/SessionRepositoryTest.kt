package no.elhub.flex.auth.db

import arrow.core.Either
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.kotest.matchers.string.shouldNotContain
import io.kotest.matchers.types.shouldBeInstanceOf
import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.auth.model.Session
import no.elhub.flex.auth.session.SessionToken
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.FlexTransaction.flexTransaction
import no.elhub.flex.shared.db.NotFoundError
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.query
import no.elhub.flex.testutil.Triggers
import no.elhub.flex.testutil.seed
import no.elhub.flex.testutil.truncate
import java.util.UUID
import kotlin.time.Clock
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

/** One statement at a time, as `flex_internal_auth`. The decisions on top of them are tested in `SessionServiceTest`. */
class SessionRepositoryTest : FunSpec({

    val repo = SessionRepositoryImpl()
    val principal = FlexPrincipal.internalAuth

    beforeEach { truncate("auth.session") }

    fun newEntity(): Long = seed(Triggers.OFF) { insertEntityIdentity("Session Repository Entity") }.entityId

    suspend fun newSession(): Session =
        with(principal) { repo.insertSession(newEntity(), Clock.System.now() + 12.hours) }.shouldBeRight()

    suspend fun newSessionWithToken(): Pair<Session, SessionToken> {
        val session = newSession()
        val token = SessionToken.generate()
        with(principal) { repo.insertToken(session.id, token, session.expiresAt) }.shouldBeRight()
        return session to token
    }

    context("insertSession") {

        test("returns the session as stored") {
            val entityId = newEntity()
            val expiresAt = Clock.System.now() + 12.hours

            val session = with(principal) { repo.insertSession(entityId, expiresAt) }.shouldBeRight()

            session.entityId shouldBe entityId
            session.expiresAt.toEpochMilliseconds() shouldBe expiresAt.toEpochMilliseconds()
        }

        test("returns a database error for an entity that does not exist") {
            with(principal) { repo.insertSession(Long.MAX_VALUE, Clock.System.now() + 1.hours) }
                .shouldBeLeft().shouldBeInstanceOf<DatabaseError>()
        }
    }

    context("insertToken") {

        test("stores the hash of the token in the session") {
            val (session, token) = newSessionWithToken()

            PostgresTestContainer.withConnection { conn ->
                conn.prepareNamed("SELECT token_hash, expires_at FROM auth.token WHERE session_id = :id", mapOf("id" to session.id))
                    .query { it.getBytes("token_hash").toList() to it.getTimestamp("expires_at").toInstant() }
                    .single() shouldBe (token.hash().toList() to session.expiresAt.let { java.time.Instant.ofEpochSecond(it.epochSeconds, it.nanosecondsOfSecond.toLong()) })
            }
        }

        test("returns a database error for a session that does not exist") {
            with(principal) { repo.insertToken(UUID.randomUUID(), SessionToken.generate(), Clock.System.now() + 1.hours) }
                .shouldBeLeft().shouldBeInstanceOf<DatabaseError>()
        }
    }

    context("findToken") {

        test("finds an unused token, without a usage time") {
            val (session, token) = newSessionWithToken()

            val stored = with(principal) { repo.findToken(token) }.shouldBeRight()

            stored.sessionId shouldBe session.id
            stored.usedAgo shouldBe null
        }

        test("tells how long ago a used token was used, by the clock of the database") {
            val (_, token) = newSessionWithToken()
            with(principal) { repo.claimToken(token) }.shouldBeRight()

            val usedAgo = with(principal) { repo.findToken(token) }.shouldBeRight().usedAgo

            usedAgo!! shouldBe usedAgo.coerceIn(0.seconds, 30.seconds)
        }

        test("returns NotFoundError for an unknown token") {
            with(principal) { repo.findToken(SessionToken.generate()) }.shouldBeLeft().shouldBeInstanceOf<NotFoundError>()
        }
    }

    context("findSessionOfToken") {

        test("finds the session, whether the token is used or not") {
            val (session, token) = newSessionWithToken()
            with(principal) { repo.claimToken(token) }.shouldBeRight()

            with(principal) { repo.findSessionOfToken(token) }.shouldBeRight() shouldBe session
        }

        test("returns NotFoundError for an unknown token") {
            with(principal) { repo.findSessionOfToken(SessionToken.generate()) }.shouldBeLeft().shouldBeInstanceOf<NotFoundError>()
        }
    }

    context("lockSession") {

        test("returns the session") {
            val session = newSession()

            with(principal) { repo.lockSession(session.id) }.shouldBeRight() shouldBe session
        }

        test("returns NotFoundError for a session that does not exist") {
            with(principal) { repo.lockSession(UUID.randomUUID()) }.shouldBeLeft().shouldBeInstanceOf<NotFoundError>()
        }
    }

    context("claimToken") {

        test("claims an unused token once") {
            val (_, token) = newSessionWithToken()

            with(principal) { repo.claimToken(token) }.shouldBeRight() shouldBe true
            with(principal) { repo.claimToken(token) }.shouldBeRight() shouldBe false
        }

        test("claims nothing for an unknown token") {
            with(principal) { repo.claimToken(SessionToken.generate()) }.shouldBeRight() shouldBe false
        }
    }

    context("deleteSession") {

        test("deletes the session and its tokens, and returns the session") {
            val (session, token) = newSessionWithToken()

            with(principal) { repo.deleteSession(session.id) }.shouldBeRight() shouldBe session

            with(principal) { repo.findToken(token) }.shouldBeLeft()
        }

        test("returns NotFoundError for a session that does not exist") {
            with(principal) { repo.deleteSession(UUID.randomUUID()) }.shouldBeLeft().shouldBeInstanceOf<NotFoundError>()
        }
    }

    context("deleteSessionOfToken") {

        test("deletes the session of a used token with all its tokens") {
            val (session, token) = newSessionWithToken()
            val other = SessionToken.generate()
            with(principal) { repo.insertToken(session.id, other, session.expiresAt) }.shouldBeRight()
            with(principal) { repo.claimToken(token) }.shouldBeRight()

            with(principal) { repo.deleteSessionOfToken(token) }.shouldBeRight() shouldBe true

            with(principal) { repo.findToken(other) }.shouldBeLeft()
        }

        test("returns false for an unknown token") {
            with(principal) { repo.deleteSessionOfToken(SessionToken.generate()) }.shouldBeRight() shouldBe false
        }
    }

    context("partitions") {

        /** The plan of the statement, as the role of the repository. */
        suspend fun plan(sql: String, params: Map<String, Any?>): String =
            with(principal) {
                flexTransaction { conn ->
                    Either.Right(conn.prepareNamed("EXPLAIN $sql", params).query { it.getString(1) }.joinToString("\n"))
                }
            }.shouldBeRight()

        val hash = SessionToken.generate().hash()

        test("the lookup of a token prunes partitions") {
            plan(SessionSql.FIND_TOKEN, mapOf("hash" to hash)) shouldContain "Subplans Removed"
        }

        test("the lookup of the session of a token prunes partitions") {
            plan(SessionSql.FIND_SESSION_OF_TOKEN, mapOf("hash" to hash)) shouldContain "Subplans Removed"
        }

        test("the claim of a token prunes partitions") {
            plan(SessionSql.CLAIM_TOKEN, mapOf("hash" to hash)) shouldContain "Subplans Removed"
        }

        test("the deletion of the session of a token prunes partitions") {
            plan(SessionSql.DELETE_SESSION_OF_TOKEN, mapOf("hash" to hash)) shouldContain "Subplans Removed"
        }

        test("without the time filter, partitions are not pruned (so the tests above are meaningful)") {
            plan("SELECT t.session_id FROM auth.token AS t WHERE t.token_hash = :hash", mapOf("hash" to hash))
                .shouldNotContain("Subplans Removed")
        }
    }
})
