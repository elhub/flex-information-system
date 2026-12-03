package no.elhub.flex.auth.session

import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.ints.shouldBeInRange
import io.kotest.matchers.longs.shouldBeInRange
import io.kotest.matchers.nulls.shouldNotBeNull
import io.kotest.matchers.shouldBe
import io.kotest.matchers.shouldNotBe
import io.ktor.client.request.header
import io.ktor.client.request.post
import io.ktor.client.statement.HttpResponse
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.setCookie
import io.ktor.server.application.install
import io.ktor.server.testing.TestApplication
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.auth.authRoutes
import no.elhub.flex.auth.config.AuthConfig
import no.elhub.flex.auth.db.AuthRepositoryImpl
import no.elhub.flex.auth.db.SessionRepositoryImpl
import no.elhub.flex.auth.plugin.configureAuthentication
import no.elhub.flex.auth.scope.DefaultEntityScopes
import no.elhub.flex.auth.scope.Scope
import no.elhub.flex.auth.scope.ScopeVerb
import no.elhub.flex.auth.token.AccessToken
import no.elhub.flex.auth.util.TEST_JWT_SECRET
import no.elhub.flex.config.Tracing
import no.elhub.flex.config.configureLogging
import no.elhub.flex.config.configureSerialization
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.testutil.SeededEntity
import no.elhub.flex.testutil.Triggers
import no.elhub.flex.testutil.seed
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import java.util.UUID
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.seconds

private const val ACCESS_COOKIE = "__Host-flex_access"
private const val SESSION_COOKIE = "__Host-flex_session"

private val repository = AuthRepositoryImpl()

private fun sessionService(config: AuthConfig = AuthConfig(TEST_JWT_SECRET)): SessionService {
    PostgresTestContainer.database // makes sure that the database is up and connected to FlexTransaction
    return SessionServiceImpl(SessionRepositoryImpl(), config)
}

private val sessions: SessionService by lazy { sessionService() }

/** `POST /auth/v1/refresh`: a new session token and a new access token, from the session token and the last access token. */
class RefreshTest : FunSpec({

    context("a valid refresh") {

        test("exchanges the session token and issues a new access token with the same claims, in the same session") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh(login.access(), login.session)

            response.status shouldBe HttpStatusCode.OK

            val newSession = SessionToken.parse(response.setCookieValue(SESSION_COOKIE)).shouldNotBeNull()
            newSession shouldNotBe login.session
            // both tokens lead to the same session, and the old one is used
            sessions.find(newSession).shouldBeRight() shouldBe sessions.find(login.session).shouldBeRight()

            val token = AccessToken.parse(response.setCookieValue(ACCESS_COOKIE)!!, TEST_JWT_SECRET).shouldBeRight()
            token.entityId shouldBe login.entity.entityId.toInt()
            token.externalId shouldBe login.entity.principal.eid
            token.role shouldBe "flex_entity"
            token.partyId shouldBe 0
            token.scope shouldBe DefaultEntityScopes
            token.expiryUnixSeconds - AccessToken.nowUnixSeconds() shouldBeInRange 110L..120L
            app.stop()
        }

        test("both cookies live as long as the session, which the refresh does not extend") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh(login.access(), login.session)

            response.setCookie().filter { it.name == ACCESS_COOKIE || it.name == SESSION_COOKIE }.forEach { cookie ->
                cookie.maxAge?.shouldBeInRange(43_190..43_200)
                cookie.secure shouldBe true
                cookie.httpOnly shouldBe true
                cookie.path shouldBe "/"
                cookie.extensions["SameSite"] shouldBe "Strict"
            }
            app.stop()
        }

        test("answers with the session, like the session endpoint, and does not allow caching") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh(login.access(), login.session)

            val body = response.json()
            body.keys shouldBe setOf("entity_id", "entity_name", "exp", "role")
            body["entity_id"]?.jsonPrimitive?.int shouldBe login.entity.entityId.toInt()
            body["role"]?.jsonPrimitive?.content shouldBe "flex_entity"
            val token = AccessToken.parse(response.setCookieValue(ACCESS_COOKIE)!!, TEST_JWT_SECRET).shouldBeRight()
            body["exp"]?.jsonPrimitive?.int?.toLong() shouldBe token.expiryUnixSeconds
            response.headers[HttpHeaders.CacheControl] shouldBe "no-store"
            response.headers[HttpHeaders.Pragma] shouldBe "no-cache"
            app.stop()
        }

        test("works with an access token that has expired, which is the normal case") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh(login.access(expiredFor = 60), login.session)

            response.status shouldBe HttpStatusCode.OK
            app.stop()
        }

        test("works again with the new cookies, as many times as needed") {
            val login = loginEntity()
            val app = testApp()

            var session: String = login.session.value
            var access = login.access(expiredFor = 1)
            repeat(3) {
                val response = app.refresh(access, SessionToken.parse(session).shouldNotBeNull())
                response.status shouldBe HttpStatusCode.OK
                session = response.setCookieValue(SESSION_COOKIE)!!
                access = response.setCookieValue(ACCESS_COOKIE)!!
            }
            app.stop()
        }

        test("a party keeps the party, the role and the scopes of the access token") {
            val member = seedMember()
            val session = login(member.entity.entityId)
            val partyToken = partyToken(member)
            val app = testApp()

            val response = app.refresh(partyToken.sign(TEST_JWT_SECRET), session)

            response.status shouldBe HttpStatusCode.OK
            val body = response.json()
            body["party_id"]?.jsonPrimitive?.int shouldBe member.partyId.toInt()
            body["party_name"]?.jsonPrimitive?.content shouldBe "Refresh SP"
            body["role"]?.jsonPrimitive?.content shouldBe "flex_service_provider"
            val token = AccessToken.parse(response.setCookieValue(ACCESS_COOKIE)!!, TEST_JWT_SECRET).shouldBeRight()
            token.copy(expiryUnixSeconds = 0) shouldBe partyToken.copy(expiryUnixSeconds = 0)
            app.stop()
        }

        test("an owner of the party refreshes with the scopes of an owner, without being a member") {
            val owner = seedOwner()
            val session = login(owner.entity.entityId)
            val partyToken = partyToken(owner)
            val app = testApp()

            val response = app.refresh(partyToken.sign(TEST_JWT_SECRET), session)

            response.status shouldBe HttpStatusCode.OK
            val token = AccessToken.parse(response.setCookieValue(ACCESS_COOKIE)!!, TEST_JWT_SECRET).shouldBeRight()
            token.partyId shouldBe owner.partyId.toInt()
            token.scope shouldBe listOf(Scope(ScopeVerb.Manage, "auth"), Scope(ScopeVerb.Manage, "data"))
            app.stop()
        }

        test("an owner that is also a member gets the scopes of the membership, like when assuming the party") {
            val owner = seedOwner()
            val membershipId = seed(Triggers.OFF) { insertPartyMembership(owner.partyId, owner.entity.entityId, listOf("manage:auth", "manage:data")) }
            val session = login(owner.entity.entityId)
            val partyToken = partyToken(owner)
            seed(Triggers.OFF) { updatePartyMembershipScopes(membershipId, listOf("manage:auth", "read:data")) }
            val app = testApp()

            val response = app.refresh(partyToken.sign(TEST_JWT_SECRET), session)

            response.status shouldBe HttpStatusCode.OK
            val token = AccessToken.parse(response.setCookieValue(ACCESS_COOKIE)!!, TEST_JWT_SECRET).shouldBeRight()
            token.scope shouldBe listOf(Scope(ScopeVerb.Manage, "auth"), Scope(ScopeVerb.Read, "data"))
            app.stop()
        }

        test("the scopes of the new access token follow the membership when it was reduced") {
            val member = seedMember(listOf("manage:auth", "manage:data"))
            val session = login(member.entity.entityId)
            val partyToken = partyToken(member)
            partyToken.scope shouldContain Scope(ScopeVerb.Manage, "data")
            member.changeScopes(listOf("manage:auth", "read:data"))
            val app = testApp()

            val response = app.refresh(partyToken.sign(TEST_JWT_SECRET), session)

            response.status shouldBe HttpStatusCode.OK
            val token = AccessToken.parse(response.setCookieValue(ACCESS_COOKIE)!!, TEST_JWT_SECRET).shouldBeRight()
            token.scope shouldBe listOf(Scope(ScopeVerb.Manage, "auth"), Scope(ScopeVerb.Read, "data"))
            token.scope shouldNotContain Scope(ScopeVerb.Manage, "data")
            app.stop()
        }

        test("a membership that got wider scopes does not widen the session") {
            val member = seedMember(listOf("manage:auth"))
            val session = login(member.entity.entityId)
            val partyToken = partyToken(member)
            member.changeScopes(listOf("manage:auth", "manage:data"))
            val app = testApp()

            val response = app.refresh(partyToken.sign(TEST_JWT_SECRET), session)

            response.status shouldBe HttpStatusCode.OK
            val token = AccessToken.parse(response.setCookieValue(ACCESS_COOKIE)!!, TEST_JWT_SECRET).shouldBeRight()
            token.scope shouldBe listOf(Scope(ScopeVerb.Manage, "auth"))
            app.stop()
        }

        test("the new access token does not outlive the session") {
            val login = loginEntity(sessionFor = 30.seconds)
            val app = testApp()

            val response = app.refresh(login.access(), login.session)

            response.status shouldBe HttpStatusCode.OK
            val token = AccessToken.parse(response.setCookieValue(ACCESS_COOKIE)!!, TEST_JWT_SECRET).shouldBeRight()
            token.expiryUnixSeconds - AccessToken.nowUnixSeconds() shouldBeInRange 25L..30L
            response.setCookie().first { it.name == SESSION_COOKIE }.maxAge?.shouldBeInRange(25..30)
            app.stop()
        }
    }

    context("what ends the session") {

        /** Both cookies are unset, which is how the browser forgets the session. */
        fun HttpResponse.shouldUnsetBothCookies() {
            setCookie().filter { it.maxAge == 0 }.map { it.name } shouldContainExactlyInAnyOrder listOf(ACCESS_COOKIE, SESSION_COOKIE)
        }

        suspend fun HttpResponse.shouldFailWith(status: HttpStatusCode, error: String, description: String) {
            this.status shouldBe status
            json().oauthError() shouldBe (error to description)
        }

        test("no session cookie") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh(login.access(), session = null)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_request", "missing session cookie")
            response.shouldUnsetBothCookies()
            app.stop()
        }

        test("a malformed session cookie is no session cookie") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh(login.access(), rawSession = "malformed")

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_request", "missing session cookie")
            app.stop()
        }

        test("no access cookie") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh(access = null, session = login.session)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_request", "missing access cookie")
            response.shouldUnsetBothCookies()
            sessions.find(login.session).shouldBeLeft()
            app.stop()
        }

        test("an access token that is not valid") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh("not.a.jwt", login.session)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_grant", "invalid access token")
            response.shouldUnsetBothCookies()
            sessions.find(login.session).shouldBeLeft()
            app.stop()
        }

        test("an access token signed with another secret") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh(login.token().sign("another secret that is long enough for hs256"), login.session)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_grant", "invalid access token")
            app.stop()
        }

        test("an access token that expired longer ago than a session can last") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh(login.access(expiredFor = 13 * 3600), login.session)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_grant", "invalid access token")
            app.stop()
        }

        test("a session token that is unknown") {
            val login = loginEntity()
            val app = testApp()

            val response = app.refresh(login.access(), SessionToken.generate())

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_grant", "invalid session token")
            response.shouldUnsetBothCookies()
            // an unknown token does not touch the session of the real one
            sessions.find(login.session).shouldBeRight()
            app.stop()
        }

        test("a session that has been ended, by logging out for instance") {
            val login = loginEntity()
            sessions.revoke(login.session).shouldBeRight()
            val app = testApp()

            val response = app.refresh(login.access(), login.session)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_grant", "invalid session token")
            response.shouldUnsetBothCookies()
            app.stop()
        }

        test("a session token of another entity than the access token ends the session") {
            val login = loginEntity()
            val other = loginEntity()
            val app = testApp()

            val response = app.refresh(other.access(), login.session)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_grant", "the session does not match the access token")
            response.shouldUnsetBothCookies()
            sessions.find(login.session).shouldBeLeft()
            // the other session is not concerned
            sessions.find(other.session).shouldBeRight()
            app.stop()
        }

        test("an identity that does not exist") {
            val login = loginEntity()
            val app = testApp()
            val ghost = login.token().copy(externalId = UUID.randomUUID().toString())

            val response = app.refresh(ghost.sign(TEST_JWT_SECRET), login.session)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_grant", "invalid access token")
            response.shouldUnsetBothCookies()
            sessions.find(login.session).shouldBeLeft()
            app.stop()
        }

        test("a membership that no longer covers any scope of the session ends the session, and no new token is issued") {
            val member = seedMember(listOf("manage:auth", "manage:data"))
            val session = login(member.entity.entityId)
            val partyToken = partyToken(member)
            member.changeScopes(listOf("read:grid"))
            val app = testApp()

            val response = app.refresh(partyToken.sign(TEST_JWT_SECRET), session)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_grant", "the party cannot be assumed any longer")
            response.shouldUnsetBothCookies()
            sessions.find(session).shouldBeLeft()
            app.stop()
        }

        test("a party that the entity no longer owns ends the session, when it is not a member either") {
            val owner = seedOwner()
            val session = login(owner.entity.entityId)
            val partyToken = partyToken(owner)
            val newOwner = seed(Triggers.OFF) { insertEntityIdentity("New Owner") }
            seed(Triggers.OFF) { changePartyOwner(owner.partyId, newOwner.entityId) }
            val app = testApp()

            val response = app.refresh(partyToken.sign(TEST_JWT_SECRET), session)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_grant", "the party cannot be assumed any longer")
            response.shouldUnsetBothCookies()
            sessions.find(session).shouldBeLeft()
            app.stop()
        }

        test("a party that the entity can no longer assume ends the session, and no new token is issued") {
            val member = seedMember()
            val session = login(member.entity.entityId)
            val partyToken = partyToken(member)
            seed(Triggers.OFF) { deletePartyMembership(member.membershipId) }
            val app = testApp()

            val response = app.refresh(partyToken.sign(TEST_JWT_SECRET), session)

            response.shouldFailWith(HttpStatusCode.BadRequest, "invalid_grant", "the party cannot be assumed any longer")
            response.shouldUnsetBothCookies()
            sessions.find(session).shouldBeLeft()
            app.stop()
        }
    }

    context("when the session cannot be deleted") {

        test("the refresh is refused as usual and the cookies are unset anyway: unlike logout, nobody can retry") {
            val login = loginEntity()
            // an access token that is not valid ends the session, but the session cannot be deleted
            val app = testApp(sessionService = { sessionService(it).failingToRevoke() })

            val response = app.refresh("not.a.jwt", login.session)

            response.status shouldBe HttpStatusCode.BadRequest
            response.json().oauthError() shouldBe ("invalid_grant" to "invalid access token")
            response.setCookie().filter { it.maxAge == 0 }.map { it.name } shouldContainExactlyInAnyOrder listOf(ACCESS_COOKIE, SESSION_COOKIE)
            app.stop()
        }
    }

    context("a session token used twice") {

        test("within the grace period is a concurrent refresh: retry, and nothing changes") {
            val login = loginEntity()
            val app = testApp()
            val first = app.refresh(login.access(), login.session)
            val newSession = SessionToken.parse(first.setCookieValue(SESSION_COOKIE)).shouldNotBeNull()

            val second = app.refresh(login.access(), login.session)

            second.status shouldBe HttpStatusCode.Conflict
            second.json().oauthError().first shouldBe "temporarily_unavailable"
            second.headers[HttpHeaders.RetryAfter] shouldBe "1"
            second.setCookie() shouldBe emptyList()
            // the session and the token of the first refresh are fine
            sessions.find(newSession).shouldBeRight()
            app.stop()
        }

        test("after the grace period is a copied token: the whole session is ended") {
            val login = loginEntity()
            val app = testApp(refreshGraceSeconds = 0)
            val first = app.refresh(login.access(), login.session)
            val newSession = SessionToken.parse(first.setCookieValue(SESSION_COOKIE)).shouldNotBeNull()

            val second = app.refresh(login.access(), login.session)

            second.status shouldBe HttpStatusCode.BadRequest
            second.json().oauthError() shouldBe ("invalid_grant" to "invalid session token")
            second.setCookie().filter { it.maxAge == 0 }.map { it.name } shouldContainExactlyInAnyOrder listOf(ACCESS_COOKIE, SESSION_COOKIE)
            // the token that the first refresh issued is gone too, so the one who copied the token is out
            sessions.find(newSession).shouldBeLeft()
            app.stop()
        }

        test("at the same time gives one new token, and the others are told to retry") {
            val login = loginEntity()
            val app = testApp()

            val responses = withContext(Dispatchers.IO) {
                List(8) { async { app.refresh(login.access(), login.session) } }.awaitAll()
            }

            responses.count { it.status == HttpStatusCode.OK } shouldBe 1
            responses.count { it.status == HttpStatusCode.Conflict } shouldBe 7
            val winner = responses.single { it.status == HttpStatusCode.OK }
            sessions.find(SessionToken.parse(winner.setCookieValue(SESSION_COOKIE)).shouldNotBeNull()).shouldBeRight()
            app.stop()
        }
    }
})

/** An entity that logged in: its session and the access token it was given. */
private class Login(val entity: SeededEntity, val session: SessionToken) {
    fun token(): AccessToken =
        AccessToken(
            entityId = entity.entityId.toInt(),
            externalId = entity.principal.eid,
            partyId = 0,
            role = "flex_entity",
            scope = DefaultEntityScopes,
            expiryUnixSeconds = AccessToken.nowUnixSeconds() + 120,
        )

    /** The JWT of the access cookie, issued [expiredFor] seconds ago if it is positive. */
    fun access(expiredFor: Long = 0): String =
        token().copy(expiryUnixSeconds = AccessToken.nowUnixSeconds() + if (expiredFor > 0) -expiredFor else 120).sign(TEST_JWT_SECRET)
}

/** Logs the entity in, with a session that lasts [sessionFor], 12 hours by default. */
private suspend fun login(entityId: Long, sessionFor: Duration = 12.hours): SessionToken =
    sessionService(AuthConfig(TEST_JWT_SECRET, sessionSeconds = sessionFor.inWholeSeconds)).create(entityId).shouldBeRight().second

private suspend fun loginEntity(sessionFor: Duration = 12.hours): Login {
    val entity = seed(Triggers.OFF) { insertEntityIdentity("Refresh Entity") }
    return Login(entity, login(entity.entityId, sessionFor))
}

private class Member(val entity: SeededEntity, val partyId: Long, val membershipId: Long)

private fun seedMember(scopes: List<String> = listOf("manage:auth")): Member =
    seed(Triggers.OFF) {
        val entity = insertEntityIdentity("Refresh Member")
        val partyId = insertServiceProvider("Refresh SP")
        Member(entity, partyId, insertPartyMembership(partyId, entity.entityId, scopes))
    }

/** An entity that owns a system operator, without being a member of it. */
private fun seedOwner(): Member =
    seed(Triggers.OFF) {
        val so = insertSystemOperator("Refresh Owned SO")
        Member(insertIdentityOf(so.entityId), so.partyId, membershipId = -1)
    }

private fun Member.changeScopes(scopes: List<String>) =
    seed(Triggers.OFF) { updatePartyMembershipScopes(membershipId, scopes) }

/** The access token of the member that has assumed the party. */
private suspend fun partyToken(member: Member): AccessToken {
    val assumed = with(member.entity.principal) { repository.assumeParty(member.partyId) }.shouldBeRight()
    return AccessToken(
        entityId = member.entity.entityId.toInt(),
        externalId = assumed.externalId,
        partyId = member.partyId.toInt(),
        role = assumed.role,
        scope = assumed.partyScopes(),
        expiryUnixSeconds = AccessToken.nowUnixSeconds() + 120,
    )
}

private fun testApp(
    refreshGraceSeconds: Long = 5,
    sessionService: (AuthConfig) -> SessionService = ::sessionService,
): TestApplication =
    TestApplication {
        application {
            install(Tracing.plugin)
            configureAuthentication(TEST_JWT_SECRET)
            configureSerialization()
            configureLogging()
            install(Koin) {
                modules(
                    module {
                        val config = AuthConfig(TEST_JWT_SECRET, refreshGraceSeconds = refreshGraceSeconds)
                        single { RefreshHandler(config, repository, sessionService(config)) }
                    },
                )
            }
            authRoutes()
        }
    }

private suspend fun TestApplication.refresh(
    access: String?,
    session: SessionToken? = null,
    rawSession: String? = session?.value,
): HttpResponse =
    client.post("/auth/v1/refresh") {
        val cookies = listOfNotNull(access?.let { "$ACCESS_COOKIE=$it" }, rawSession?.let { "$SESSION_COOKIE=$it" }).joinToString("; ")
        if (cookies.isNotEmpty()) header(HttpHeaders.Cookie, cookies)
    }

private fun HttpResponse.setCookieValue(name: String): String? = setCookie().firstOrNull { it.name == name && it.maxAge != 0 }?.value

private suspend fun HttpResponse.json(): JsonObject = Json.parseToJsonElement(bodyAsText()).jsonObject

private fun JsonObject.oauthError(): Pair<String, String> =
    getValue("error").jsonPrimitive.content to getValue("error_description").jsonPrimitive.content
