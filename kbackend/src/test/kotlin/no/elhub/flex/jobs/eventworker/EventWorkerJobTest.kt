package no.elhub.flex.jobs.eventworker

import arrow.core.Either
import arrow.core.right
import com.zaxxer.hikari.HikariDataSource
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.launch
import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.jobs.JobError
import no.elhub.flex.jobs.eventworker.consumer.ConsumerError
import no.elhub.flex.jobs.eventworker.consumer.Event
import no.elhub.flex.jobs.eventworker.consumer.EventConsumer
import no.elhub.flex.jobs.eventworker.consumer.EventConsumerRepositoryImpl
import no.elhub.flex.jobs.eventworker.consumer.StartFrom
import no.elhub.flex.jobs.eventworker.event.EventRepositoryImpl
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.testutil.truncate
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

/** A consumer that only remembers which events it was given. */
private class EventListConsumer(override val name: String, override val startFrom: StartFrom = StartFrom.LATEST) : EventConsumer {
    val handled = CopyOnWriteArrayList<Long>()

    context(principal: FlexPrincipal)
    override suspend fun handle(event: Event): Either<ConsumerError, Unit> {
        handled += event.id
        return Unit.right()
    }
}

/** Runs [EventWorkerJob] as a loop against the real database. */
class EventWorkerJobTest : FunSpec({

    val dataSource = PostgresTestContainer.dataSource()
    val config = EventWorkerConfig(pollInterval = 50.milliseconds, batchSize = 2)

    fun job(vararg consumers: EventConsumer, pool: HikariDataSource = dataSource) =
        EventWorkerJob(
            EventConsumers(consumers.toList()),
            EventRepositoryImpl(),
            EventConsumerRepositoryImpl(pool),
            config,
            pool,
        )

    /** Events are only read when they are old enough, so they are recorded an hour back in time. */
    fun insertOldEvent(): Long = PostgresTestContainer.withConnection { conn ->
        conn.createStatement().use { stmt ->
            stmt.executeQuery(
                """
                INSERT INTO flex.event (type, source_resource, source_id, recorded_by, record_time_range)
                VALUES ('no.elhub.flex.unknown_resource.create', 'unknown_resource', 1, 0,
                    tstzrange(now() - interval '1 hour', null, '[)'))
                RETURNING id
                """.trimIndent(),
            ).use { rs ->
                rs.next()
                rs.getLong(1)
            }
        }
    }

    fun position(name: String): Long? = PostgresTestContainer.withConnection { conn ->
        conn.prepareStatement("SELECT last_event_id FROM flex.event_consumer WHERE name = ?").use { stmt ->
            stmt.setString(1, name)
            stmt.executeQuery().use { rs -> if (rs.next()) rs.getLong(1) else null }
        }
    }

    beforeEach { truncate("flex.event", "flex.notification", "flex.event_consumer") }

    afterSpec { dataSource.close() }

    test("a new consumer starts after the events that exist, and then handles the ones that arrive later") {
        val existing = List(3) { insertOldEvent() }
        val consumer = EventListConsumer("latest")

        val running = launch { job(consumer).run() }
        eventually(10.seconds) { position("latest") shouldBe existing.last() }

        val later = List(3) { insertOldEvent() }
        eventually(10.seconds) { consumer.handled shouldContainExactly later }

        running.isActive shouldBe true
        running.cancelAndJoin()
    }

    test("a new consumer that starts from the earliest event handles the events that exist") {
        val existing = List(3) { insertOldEvent() }
        val consumer = EventListConsumer("earliest", StartFrom.EARLIEST)

        val running = launch { job(consumer).run() }
        eventually(10.seconds) { consumer.handled shouldContainExactly existing }
        running.cancelAndJoin()
    }

    test("a consumer that has a position continues after it") {
        val events = List(3) { insertOldEvent() }
        PostgresTestContainer.withConnection { conn ->
            conn.prepareStatement("INSERT INTO flex.event_consumer (name, last_event_id) VALUES ('known', ?)").use {
                it.setLong(1, events.first())
                it.executeUpdate()
            }
        }
        val consumer = EventListConsumer("known", StartFrom.EARLIEST)

        val running = launch { job(consumer).run() }
        eventually(10.seconds) { consumer.handled shouldContainExactly events.drop(1) }
        running.cancelAndJoin()
    }

    test("every consumer handles all the events") {
        val events = List(3) { insertOldEvent() }
        val first = EventListConsumer("first", StartFrom.EARLIEST)
        val second = EventListConsumer("second", StartFrom.EARLIEST)

        val running = launch { job(first, second).run() }
        eventually(10.seconds) {
            first.handled shouldContainExactly events
            second.handled shouldContainExactly events
        }
        running.cancelAndJoin()
    }

    test("fails when two consumers have the same name") {
        job(EventListConsumer("same"), EventListConsumer("same")).run()
            .shouldBeLeft().shouldBeInstanceOf<JobError.ConfigError>()
    }

    test("fails when the connection pool is too small for the consumers") {
        val smallPool = PostgresTestContainer.dataSource(maximumPoolSize = 1)
        try {
            job(EventListConsumer("consumer"), pool = smallPool).run()
                .shouldBeLeft().shouldBeInstanceOf<JobError.ConfigError>()
        } finally {
            smallPool.close()
        }
    }
})
