package no.elhub.flex.jobs.eventworker.consumer

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import io.kotest.assertions.nondeterministic.eventually
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.cancelAndJoin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import no.elhub.flex.jobs.eventworker.EventWorkerConfig
import no.elhub.flex.jobs.eventworker.event.EventRepository
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.shared.db.DatabaseError
import no.elhub.flex.shared.db.RepositoryError
import java.time.OffsetDateTime
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private const val TYPE_A = "no.elhub.flex.a.create"
private const val TYPE_B = "no.elhub.flex.b.create"

private fun event(id: Long, type: String = TYPE_A) =
    Event(id, type, sourceId = 1, subjectId = null, recordedAt = OffsetDateTime.now(), recordedBy = 0)

private class FakeEventRepository(private val events: List<Event>) : EventRepository {
    context(principal: FlexPrincipal)
    override suspend fun getEvents(afterId: Long, limit: Int): Either<RepositoryError, List<Event>> =
        events.filter { it.id > afterId }.take(limit).right()

    context(principal: FlexPrincipal)
    override suspend fun getLatestPosition(): Either<RepositoryError, Long> = (events.maxOfOrNull { it.id } ?: 0).right()
}

private class FakeEventConsumerRepository(initial: Long = 0, var locked: Boolean = false) : EventConsumerRepository {
    var lostLockChecks = 0
    val positions = ConcurrentHashMap<String, Long>().apply { put("test", initial) }
    val advances = CopyOnWriteArrayList<Long>()
    var failReads = 0

    context(principal: FlexPrincipal)
    override suspend fun register(name: String, startPosition: Long): Either<RepositoryError, Unit> = Unit.right()

    context(principal: FlexPrincipal)
    override suspend fun getPosition(name: String): Either<RepositoryError, Long> =
        if (failReads > 0) {
            failReads--
            DatabaseError("boom").left()
        } else {
            positions.getValue(name).right()
        }

    context(principal: FlexPrincipal)
    override suspend fun advance(name: String, eventId: Long): Either<RepositoryError, Unit> {
        positions.merge(name, eventId) { old, new -> maxOf(old, new) }
        advances += eventId
        return Unit.right()
    }

    override suspend fun <T> withLock(name: String, block: suspend (lock: ConsumerLock) -> T): T? =
        if (locked) {
            null
        } else {
            block(
                object : ConsumerLock {
                    override fun ensureHeld() {
                        if (lostLockChecks > 0) {
                            lostLockChecks--
                            throw LockLostException(name)
                        }
                    }
                },
            )
        }
}

private class RecordingConsumer(
    private val handled: (Event) -> Boolean = { true },
    private val failures: MutableMap<Long, Int> = mutableMapOf(),
    private val throwInstead: Boolean = false,
) : EventConsumer {
    override val name = "test"
    val calls = CopyOnWriteArrayList<Long>()

    override fun handles(event: Event) = handled(event)

    context(principal: FlexPrincipal)
    override suspend fun handle(event: Event): Either<ConsumerError, Unit> {
        calls += event.id
        val remaining = failures[event.id] ?: 0
        if (remaining > 0) {
            failures[event.id] = remaining - 1
            if (throwInstead) error("thrown")
            return ConsumerError("failed").left()
        }
        return Unit.right()
    }
}

class EventConsumerRunnerTest : FunSpec({

    val config = EventWorkerConfig(
        pollInterval = 10.milliseconds,
        batchSize = 2,
        initialBackoff = 1.milliseconds,
        maxBackoff = 5.milliseconds,
        lockRetryInterval = 10.milliseconds,
    )

    fun runner(events: List<Event>, repository: FakeEventConsumerRepository) = EventConsumerRunner(FakeEventRepository(events), repository, config)

    suspend fun poll(runner: EventConsumerRunner, consumer: EventConsumer, position: Long): Long =
        with(FlexPrincipal.internalEventNotification) { runner.poll(consumer, position) }

    test("gives the events one by one, in order, and moves the position after each") {
        val repository = FakeEventConsumerRepository()
        val consumer = RecordingConsumer()

        val position = poll(runner(listOf(event(1), event(2), event(3)), repository), consumer, 0)

        position shouldBe 2
        consumer.calls shouldBe listOf(1L, 2L)
        repository.advances shouldBe listOf(1L, 2L)
    }

    test("returns the same position when there are no events") {
        val repository = FakeEventConsumerRepository()

        poll(runner(emptyList(), repository), RecordingConsumer(), 7) shouldBe 7

        repository.advances shouldBe emptyList()
    }

    test("only gives events after the position") {
        val consumer = RecordingConsumer()

        poll(runner(listOf(event(1), event(2), event(3)), FakeEventConsumerRepository()), consumer, 1) shouldBe 3

        consumer.calls shouldBe listOf(2L, 3L)
    }

    test("moves the position past events that the consumer does not handle") {
        val repository = FakeEventConsumerRepository()
        val consumer = RecordingConsumer(handled = { it.type == TYPE_A })

        val position = poll(runner(listOf(event(1, TYPE_A), event(2, TYPE_B)), repository), consumer, 0)

        position shouldBe 2
        consumer.calls shouldBe listOf(1L)
        repository.advances shouldBe listOf(1L, 2L)
    }

    test("moves the position once for a batch of events that the consumer does not handle") {
        val repository = FakeEventConsumerRepository()
        val consumer = RecordingConsumer(handled = { false })

        poll(runner(listOf(event(1), event(2)), repository), consumer, 0) shouldBe 2

        consumer.calls shouldBe emptyList()
        repository.advances shouldBe listOf(2L)
    }

    test("tries an event again until it is handled, and does not move on before") {
        val repository = FakeEventConsumerRepository()
        val consumer = RecordingConsumer(failures = mutableMapOf(1L to 3))

        poll(runner(listOf(event(1), event(2)), repository), consumer, 0) shouldBe 2

        consumer.calls shouldBe listOf(1L, 1L, 1L, 1L, 2L)
        repository.advances shouldBe listOf(1L, 2L)
    }

    test("an exception from the consumer is a failure that is tried again") {
        val repository = FakeEventConsumerRepository()
        val consumer = RecordingConsumer(failures = mutableMapOf(1L to 1), throwInstead = true)

        poll(runner(listOf(event(1)), repository), consumer, 0) shouldBe 1

        consumer.calls shouldBe listOf(1L, 1L)
    }

    test("does not move the position while the consumer keeps failing") {
        val repository = FakeEventConsumerRepository()
        val consumer = RecordingConsumer(failures = mutableMapOf(1L to Int.MAX_VALUE))

        val running = launch { poll(runner(listOf(event(1)), repository), consumer, 0) }
        eventually(5.seconds) { (consumer.calls.size > 1) shouldBe true }
        running.cancelAndJoin()

        repository.advances shouldBe emptyList()
    }

    test("run continues from the stored position and keeps polling") {
        val repository = FakeEventConsumerRepository(initial = 1)
        val consumer = RecordingConsumer()

        val running = launch { runner(listOf(event(1), event(2), event(3)), repository).run(consumer) }
        eventually(5.seconds) { repository.positions.getValue("test") shouldBe 3 }
        delay(50.milliseconds)
        running.isActive shouldBe true
        running.cancelAndJoin()

        consumer.calls shouldBe listOf(2L, 3L)
    }

    test("run does nothing while another instance holds the lock, and starts when it is released") {
        val repository = FakeEventConsumerRepository(locked = true)
        val consumer = RecordingConsumer()

        val running = launch { runner(listOf(event(1)), repository).run(consumer) }
        delay(100.milliseconds)
        consumer.calls shouldBe emptyList()

        repository.locked = false
        eventually(5.seconds) { consumer.calls shouldBe listOf(1L) }
        running.cancelAndJoin()
    }

    test("run starts again after an unexpected error") {
        val repository = FakeEventConsumerRepository().apply { failReads = 2 }
        val consumer = RecordingConsumer()

        val running = launch { runner(listOf(event(1)), repository).run(consumer) }
        eventually(5.seconds) { consumer.calls shouldBe listOf(1L) }
        running.cancelAndJoin()
    }

    test("run starts again after the lock was lost, without handling events in between") {
        val repository = FakeEventConsumerRepository().apply { lostLockChecks = 2 }
        val consumer = RecordingConsumer()

        val running = launch { runner(listOf(event(1)), repository).run(consumer) }
        eventually(5.seconds) { consumer.calls shouldBe listOf(1L) }
        running.cancelAndJoin()
    }
})
