package no.elhub.flex.jobs.eventworker.event

import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.testutil.truncate

private const val TYPE = "no.elhub.flex.unknown_resource.create"

private const val OLD = 3600L
private const val RECENT = 1L

class EventRepositoryTest : FunSpec({

    val repository = EventRepositoryImpl()

    /** Inserts an event that was recorded [ageSeconds] ago. */
    fun insertEvent(ageSeconds: Long = OLD): Long = PostgresTestContainer.withConnection { conn ->
        conn.prepareStatement(
            """
            INSERT INTO flex.event (type, source_resource, source_id, recorded_by, record_time_range)
            VALUES (?, 'unknown_resource', 1, 0, tstzrange(now() - make_interval(secs => ?), null, '[)'))
            RETURNING id
            """.trimIndent(),
        ).use { stmt ->
            stmt.setString(1, TYPE)
            stmt.setLong(2, ageSeconds)
            stmt.executeQuery().use { rs ->
                rs.next()
                rs.getLong(1)
            }
        }
    }

    suspend fun readIds(afterId: Long = 0, limit: Int = 100): List<Long> =
        with(FlexPrincipal.internalEventNotification) {
            repository.getEvents(afterId, limit).shouldBeRight().map { it.id }
        }

    suspend fun latestPosition(): Long =
        with(FlexPrincipal.internalEventNotification) { repository.getLatestPosition().shouldBeRight() }

    beforeEach { truncate("flex.event") }

    test("returns the events after the given ID, oldest first") {
        val ids = List(3) { insertEvent() }

        readIds() shouldBe ids
        readIds(afterId = ids[0]) shouldBe ids.drop(1)
        readIds(afterId = ids[2]) shouldBe emptyList()
    }

    test("returns at most the limit") {
        val ids = List(3) { insertEvent() }

        readIds(limit = 2) shouldBe ids.take(2)
    }

    test("maps the fields of the event") {
        insertEvent()

        with(FlexPrincipal.internalEventNotification) {
            val event = repository.getEvents(0, 10).shouldBeRight().single()
            event.type shouldBe TYPE
            event.sourceId shouldBe 1
            event.subjectId shouldBe null
            event.recordedBy shouldBe 0
        }
    }

    test("does not return events that are too recent") {
        val old = insertEvent(OLD)
        insertEvent(RECENT)

        readIds() shouldBe listOf(old)
    }

    test("stops at the first event that is too recent, even if later events are old enough") {
        // an event can be recorded (when its transaction starts) after an event with a higher ID
        val first = insertEvent(OLD)
        insertEvent(RECENT)
        insertEvent(OLD)

        readIds() shouldBe listOf(first)
    }

    test("the latest position is the last event when there are no events that are too recent") {
        insertEvent()
        val last = insertEvent()

        latestPosition() shouldBe last
    }

    test("the latest position is before the first event that is too recent") {
        val old = insertEvent(OLD)
        insertEvent(RECENT)

        latestPosition() shouldBe old
    }

    test("the latest position is zero when there are no events") {
        latestPosition() shouldBe 0
    }
})
