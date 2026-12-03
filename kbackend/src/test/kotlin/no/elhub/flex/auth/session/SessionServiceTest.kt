package no.elhub.flex.auth.session

import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.longs.shouldBeInRange
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.auth.config.AuthConfig
import no.elhub.flex.auth.db.SessionRepositoryImpl
import no.elhub.flex.auth.model.RefreshResult
import no.elhub.flex.auth.model.Session
import no.elhub.flex.auth.util.TEST_JWT_SECRET
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.NotFoundError
import no.elhub.flex.shared.db.prepareNamed
import no.elhub.flex.shared.db.query
import no.elhub.flex.testutil.Triggers
import no.elhub.flex.testutil.seed
import no.elhub.flex.testutil.truncate
import kotlin.time.Clock

/** What [SessionService.create] returns: the session, and the first token of the session. */
private val Pair<Session, SessionToken>.session: Session get() = first
private val Pair<Session, SessionToken>.token: SessionToken get() = second

class SessionServiceTest : FunSpec({

    val config = AuthConfig(TEST_JWT_SECRET)
    val service = SessionServiceImpl(SessionRepositoryImpl(), config)

    beforeEach { truncate("auth.session") }

    fun newEntity(): Long = seed(Triggers.OFF) { insertEntityIdentity("Session Entity") }.entityId

    suspend fun login(entityId: Long = newEntity()): Pair<Session, SessionToken> = service.create(entityId).shouldBeRight()

    /** The new token of a refresh that is expected to succeed. */
    fun RefreshResult.newToken(): SessionToken = shouldBeInstanceOf<RefreshResult.Refreshed>().token

    /** Whether each row of auth.token for the hash is marked as used. */
    fun tokenRows(token: SessionToken): List<Boolean> =
        PostgresTestContainer.withConnection { conn ->
            conn.prepareNamed("SELECT used_at IS NOT NULL AS used FROM auth.token WHERE token_hash = :hash", mapOf("hash" to token.hash()))
                .query { it.getBoolean("used") }
        }

    fun tokensOf(session: Session): Int =
        PostgresTestContainer.withConnection { conn ->
            conn.prepareNamed("SELECT count(*) AS n FROM auth.token WHERE session_id = :id", mapOf("id" to session.id))
                .query { it.getInt("n") }.single()
        }

    fun sessions(): Int =
        PostgresTestContainer.withConnection { conn ->
            conn.prepareNamed("SELECT count(*) AS n FROM auth.session", emptyMap()).query { it.getInt("n") }.single()
        }

    /** A token and its session that expired an hour ago, which the service cannot create. */
    fun expiredLogin(): SessionToken {
        val entityId = newEntity()
        val token = SessionToken.generate()
        PostgresTestContainer.withConnection { conn ->
            conn.autoCommit = false
            val id = conn.prepareNamed(
                "INSERT INTO auth.session (entity_id, expires_at) VALUES (:entity_id, now() - interval '1 hour') RETURNING id",
                mapOf("entity_id" to entityId),
            ).query { it.getObject("id") }.single()
            conn.prepareNamed(
                "INSERT INTO auth.token (token_hash, session_id, expires_at) VALUES (:hash, :id, now() - interval '1 hour')",
                mapOf("hash" to token.hash(), "id" to id),
            ).use { it.executeUpdate() }
            conn.commit()
        }
        return token
    }

    context("create") {

        test("creates a session of the entity, with a first token that finds it") {
            val entityId = newEntity()

            val created = service.create(entityId).shouldBeRight()

            created.session.entityId shouldBe entityId
            service.find(created.token).shouldBeRight() shouldBe created.session
        }

        test("the session lasts as long as the configuration says") {
            val shortLived = SessionServiceImpl(SessionRepositoryImpl(), AuthConfig(TEST_JWT_SECRET, sessionSeconds = 90))

            val created = shortLived.create(newEntity()).shouldBeRight()

            (created.session.expiresAt - Clock.System.now()).inWholeSeconds shouldBeInRange 85L..90L
        }

        test("stores the hash of the token, not the token") {
            val created = login()

            tokenRows(created.token) shouldBe listOf(false)
            PostgresTestContainer.withConnection { conn ->
                conn.prepareNamed("SELECT token_hash FROM auth.token WHERE session_id = :id", mapOf("id" to created.session.id))
                    .query { it.getBytes("token_hash").toList() }
                    .single() shouldBe created.token.hash().toList()
            }
        }

        test("every session has its own token") {
            login().token shouldNotBe login().token
        }

        test("returns a database error and creates nothing when the entity does not exist") {
            service.create(Long.MAX_VALUE).shouldBeLeft().shouldBeInstanceOf<DatabaseError>()

            sessions() shouldBe 0
        }
    }

    context("find") {

        test("returns NotFoundError for an unknown token") {
            service.find(SessionToken.generate()).shouldBeLeft().shouldBeInstanceOf<NotFoundError>()
        }

        test("returns NotFoundError for an expired token") {
            service.find(expiredLogin()).shouldBeLeft().shouldBeInstanceOf<NotFoundError>()
        }

        test("finds the session of a token that has been used") {
            val created = login()
            service.refresh(created.token).shouldBeRight()

            service.find(created.token).shouldBeRight() shouldBe created.session
        }
    }

    context("refresh") {

        test("exchanges the token for a new one in the same session, with the same expiry") {
            val created = login()

            val result = service.refresh(created.token).shouldBeRight()

            val next = result.newToken()
            result shouldBe RefreshResult.Refreshed(created.session, next)
            next shouldNotBe created.token
            tokenRows(created.token) shouldBe listOf(true)
            tokenRows(next) shouldBe listOf(false)
            service.find(next).shouldBeRight() shouldBe created.session
            tokensOf(created.session) shouldBe 2
        }

        test("the new token can be refreshed in turn, and the session keeps all its tokens") {
            val created = login()

            val second = service.refresh(created.token).shouldBeRight().newToken()
            val third = service.refresh(second).shouldBeRight().newToken()

            tokensOf(created.session) shouldBe 3
            service.find(third).shouldBeRight() shouldBe created.session
        }

        test("a token used a moment ago gives RecentlyUsed and changes nothing") {
            val created = login()
            val next = service.refresh(created.token).shouldBeRight().newToken()

            val result = service.refresh(created.token).shouldBeRight()

            result shouldBe RefreshResult.RecentlyUsed
            tokensOf(created.session) shouldBe 2
            service.find(next).shouldBeRight() shouldBe created.session
        }

        test("a token used earlier than the grace period gives Reused and deletes the session with all its tokens") {
            val noGrace = SessionServiceImpl(SessionRepositoryImpl(), AuthConfig(TEST_JWT_SECRET, refreshGraceSeconds = 0))
            val created = noGrace.create(newEntity()).shouldBeRight()
            val next = noGrace.refresh(created.token).shouldBeRight().newToken()

            val result = noGrace.refresh(created.token).shouldBeRight()

            result shouldBe RefreshResult.Reused(created.session)
            service.find(created.token).shouldBeLeft()
            service.find(next).shouldBeLeft()
            sessions() shouldBe 0
        }

        test("an unknown token gives Unknown") {
            service.refresh(SessionToken.generate()).shouldBeRight() shouldBe RefreshResult.Unknown
        }

        test("an expired token gives Unknown and nothing is stored") {
            val token = expiredLogin()

            service.refresh(token).shouldBeRight() shouldBe RefreshResult.Unknown

            sessions() shouldBe 1
            PostgresTestContainer.withConnection { conn ->
                conn.prepareNamed("SELECT count(*) AS n FROM auth.token", emptyMap()).query { it.getInt("n") }.single()
            } shouldBe 1
        }

        test("a token whose session has been deleted gives Unknown") {
            val created = login()
            service.revoke(created.token).shouldBeRight()

            service.refresh(created.token).shouldBeRight() shouldBe RefreshResult.Unknown
        }

        test("concurrent refreshes of the same token give one new token, the others RecentlyUsed") {
            val created = login()

            val results = withContext(Dispatchers.IO) {
                List(10) { async { service.refresh(created.token).shouldBeRight() } }.awaitAll()
            }

            results.count { it is RefreshResult.Refreshed } shouldBe 1
            results.count { it == RefreshResult.RecentlyUsed } shouldBe 9
            tokensOf(created.session) shouldBe 2
            tokenRows(results.single { it is RefreshResult.Refreshed }.newToken()) shouldBe listOf(false)
        }

        test("a logout racing a refresh never fails, and always ends with the session deleted") {
            repeat(20) {
                val created = login()

                val results = withContext(Dispatchers.IO) {
                    coroutineScope {
                        val refresh = async { service.refresh(created.token) }
                        val revoke = async { service.revoke(created.token) }
                        listOf(refresh.await(), revoke.await())
                    }
                }

                results.forEach { it.shouldBeRight() }
                tokensOf(created.session) shouldBe 0
            }
            sessions() shouldBe 0
        }
    }

    context("revoke") {

        test("deletes the session and all its tokens when given the newest token") {
            val created = login()
            val second = service.refresh(created.token).shouldBeRight().newToken()

            service.revoke(second).shouldBeRight() shouldBe true

            tokensOf(created.session) shouldBe 0
            sessions() shouldBe 0
        }

        test("deletes the newer tokens too when given an old, used token") {
            val created = login()
            val second = service.refresh(created.token).shouldBeRight().newToken()
            val third = service.refresh(second).shouldBeRight().newToken()

            service.revoke(created.token).shouldBeRight() shouldBe true

            tokensOf(created.session) shouldBe 0
            service.find(third).shouldBeLeft()
        }

        test("leaves the other sessions alone") {
            val mine = login()
            val theirs = login()

            service.revoke(mine.token).shouldBeRight() shouldBe true

            service.find(theirs.token).shouldBeRight() shouldBe theirs.session
        }

        test("returns false for an unknown or expired token, and when called again") {
            val created = login()

            service.revoke(SessionToken.generate()).shouldBeRight() shouldBe false
            service.revoke(expiredLogin()).shouldBeRight() shouldBe false
            service.revoke(created.token).shouldBeRight() shouldBe true
            service.revoke(created.token).shouldBeRight() shouldBe false
        }
    }
})
