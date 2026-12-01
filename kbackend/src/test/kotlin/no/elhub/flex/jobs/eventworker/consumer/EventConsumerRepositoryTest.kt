package no.elhub.flex.jobs.eventworker.consumer

import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.testutil.truncate
import kotlin.time.Duration.Companion.seconds

class EventConsumerRepositoryTest : FunSpec({

    val dataSource = PostgresTestContainer.dataSource()
    val repository = EventConsumerRepositoryImpl(dataSource)

    suspend fun <T> asEventWorker(block: suspend FlexPrincipal.() -> T): T = FlexPrincipal.internalEventNotification.block()

    suspend fun register(name: String, startPosition: Long) =
        asEventWorker { repository.register(name, startPosition).shouldBeRight() }

    suspend fun position(name: String): Long = asEventWorker { repository.getPosition(name).shouldBeRight() }

    beforeEach { truncate("flex.event_consumer") }

    afterSpec { dataSource.close() }

    test("a new consumer gets the start position") {
        register("c", startPosition = 7)

        position("c") shouldBe 7
    }

    test("registering again keeps the position") {
        register("c", startPosition = 0)
        asEventWorker { repository.advance("c", 9).shouldBeRight() }

        register("c", startPosition = 0)
        register("c", startPosition = 20)

        position("c") shouldBe 9
    }

    test("every consumer has its own position") {
        register("a", startPosition = 0)
        register("b", startPosition = 0)

        asEventWorker { repository.advance("a", 5).shouldBeRight() }

        position("a") shouldBe 5
        position("b") shouldBe 0
    }

    test("the position never moves backwards") {
        register("c", startPosition = 0)

        asEventWorker { repository.advance("c", 10).shouldBeRight() }
        asEventWorker { repository.advance("c", 4).shouldBeRight() }

        position("c") shouldBe 10
    }

    test("the position of a consumer that is not registered cannot be read") {
        asEventWorker { repository.getPosition("unknown").shouldBeLeft() }
    }

    test("the lock of a consumer cannot be taken twice, but the lock of another consumer can") {
        var tookLockOfSameConsumer: String? = "not run"
        var tookLockOfOtherConsumer: String? = "not run"

        repository.withLock("consumer-a") {
            tookLockOfSameConsumer = repository.withLock("consumer-a") { "locked" }
            tookLockOfOtherConsumer = repository.withLock("consumer-b") { "locked" }
        }

        tookLockOfSameConsumer shouldBe null
        tookLockOfOtherConsumer shouldBe "locked"
    }

    test("the lock is released when the block ends, also when it fails") {
        repository.withLock("c") { "first" } shouldBe "first"
        runCatching { repository.withLock("c") { error("boom") } }
        repository.withLock("c") { "after failure" } shouldBe "after failure"
    }

    /** Ends the database session that holds the lock, like a network failure would. */
    fun terminateSessionHoldingLockOf(name: String) = PostgresTestContainer.withConnection { conn ->
        conn.prepareStatement(
            """
            SELECT pg_terminate_backend(l.pid)
            FROM pg_locks AS l,
                (SELECT hashtextextended(?, 0) AS key) AS k
            WHERE l.locktype = 'advisory'
                AND l.classid = ((k.key >> 32) & x'FFFFFFFF'::bigint)::bigint::oid
                AND l.objid = (k.key & x'FFFFFFFF'::bigint)::bigint::oid
            """.trimIndent(),
        ).use { stmt ->
            stmt.setString(1, "event_consumer:$name")
            stmt.executeQuery().use { rs -> check(rs.next()) { "No session holds the lock of $name" } }
        }
    }

    test("the lock is held as long as its connection is alive") {
        repository.withLock("c") { lock -> lock.ensureHeld() }
    }

    test("a lost lock is noticed, and the consumer can take the lock again afterwards") {
        val result = runCatching {
            repository.withLock("c") { lock ->
                lock.ensureHeld()
                terminateSessionHoldingLockOf("c")
                eventually(5.seconds) { shouldThrow<LockLostException> { lock.ensureHeld() } }
            }
        }

        result.isSuccess shouldBe true
        repository.withLock("c") { "taken again" } shouldBe "taken again"
    }
})
