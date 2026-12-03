package no.elhub.flex.jobs.eventworker.notification

import arrow.core.Either
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldNotContain
import io.kotest.matchers.shouldBe
import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.jobs.eventworker.PartyRepositoryImpl
import no.elhub.flex.jobs.eventworker.consumer.ConsumerError
import no.elhub.flex.jobs.eventworker.consumer.Event
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.testutil.seed
import no.elhub.flex.testutil.truncate
import java.time.OffsetDateTime

private const val SOPT_CREATE = "no.elhub.flex.system_operator_product_type.create"
private const val UNKNOWN_TYPE = "no.elhub.flex.unknown_resource.create"

private data class Fixture(val systemOperatorId: Long, val serviceProviderId: Long)

/**
 * Runs [NotificationConsumer] with the real repositories.
 * The events are the ones created by the database triggers when the test data is inserted.
 */
class NotificationConsumerTest : FunSpec({

    val consumer = NotificationConsumer(
        NotificationRepositoryImpl(),
        PartyRepositoryImpl(),
        NotificationRecipientRepositoryImpl(),
    )

    /**
     * Reads the events directly, as they are too recent for the event repository. They must keep their time,
     * since the recipients depend on the state of the data at that time.
     */
    fun allEvents(): List<Event> = PostgresTestContainer.withConnection { conn ->
        conn.createStatement().use { stmt ->
            stmt.executeQuery(
                "SELECT id, type::text, source_id, subject_id, lower(record_time_range), recorded_by FROM flex.event ORDER BY id",
            ).use { rs ->
                generateSequence {
                    if (!rs.next()) {
                        null
                    } else {
                        Event(
                            id = rs.getLong(1),
                            type = rs.getString(2),
                            sourceId = rs.getLong(3),
                            subjectId = rs.getLong(4).takeUnless { rs.wasNull() },
                            recordedAt = rs.getObject(5, OffsetDateTime::class.java),
                            recordedBy = rs.getLong(6),
                        )
                    }
                }.toList()
            }
        }
    }

    suspend fun handleAll(): List<Either<ConsumerError, Unit>> =
        with(FlexPrincipal.internalEventNotification) { allEvents().map { consumer.handle(it) } }

    fun insertUnknownEvent(): Long = PostgresTestContainer.withConnection { conn ->
        conn.createStatement().use { stmt ->
            stmt.executeQuery(
                "INSERT INTO flex.event (type, source_resource, source_id, recorded_by) " +
                    "VALUES ('$UNKNOWN_TYPE', 'unknown_resource', 1, 0) RETURNING id",
            ).use { rs ->
                rs.next()
                rs.getLong(1)
            }
        }
    }

    fun isProcessed(eventId: Long): Boolean = PostgresTestContainer.withConnection { conn ->
        conn.prepareStatement("SELECT processed FROM flex.event WHERE id = ?").use { stmt ->
            stmt.setLong(1, eventId)
            stmt.executeQuery().use { rs ->
                rs.next()
                rs.getBoolean(1)
            }
        }
    }

    fun activateParty(partyId: Long) = PostgresTestContainer.withConnection { conn ->
        conn.autoCommit = false
        conn.createStatement().use { it.execute("SELECT flex.set_entity_party_identity(0, 0, 0)") }
        conn.prepareStatement("UPDATE flex.party SET status = 'active' WHERE id = ?").use { stmt ->
            stmt.setLong(1, partyId)
            stmt.executeUpdate()
        }
        conn.commit()
    }

    /** A system operator product type is created, which notifies the system operator and all active service providers. */
    fun seedProductTypeCreation(): Fixture {
        // the service provider is created before the event, so that it is in the party history at that time
        val serviceProvider = seed { insertPartyWithIdentity("Test SP", "service_provider", "flex_service_provider") }
        activateParty(serviceProvider.partyId)
        val systemOperatorId = seed {
            val systemOperatorId = insertSystemOperator().partyId
            insertSystemOperatorProductType(systemOperatorId, insertProductType())
            systemOperatorId
        }
        return Fixture(systemOperatorId, serviceProvider.partyId)
    }

    fun eventIds(type: String): List<Long> = PostgresTestContainer.withConnection { conn ->
        conn.prepareStatement("SELECT id FROM flex.event WHERE type::text = ? ORDER BY id").use { stmt ->
            stmt.setString(1, type)
            stmt.executeQuery().use { rs -> generateSequence { if (rs.next()) rs.getLong(1) else null }.toList() }
        }
    }

    fun notifiedParties(eventId: Long): List<Long> = PostgresTestContainer.withConnection { conn ->
        conn.prepareStatement("SELECT party_id FROM flex.notification WHERE event_id = ? ORDER BY party_id").use { stmt ->
            stmt.setLong(1, eventId)
            stmt.executeQuery().use { rs -> generateSequence { if (rs.next()) rs.getLong(1) else null }.toList() }
        }
    }

    beforeEach {
        truncate("flex.event", "flex.notification", "flex.party", "flex.entity", "flex.product_type")
    }

    test("notifies the parties of the event") {
        val fixture = seedProductTypeCreation()
        val eventId = eventIds(SOPT_CREATE).single()

        handleAll().forEach { it.shouldBeRight() }

        notifiedParties(eventId).apply {
            shouldContain(fixture.systemOperatorId)
            shouldContain(fixture.serviceProviderId)
        }
    }

    test("does not notify the party that caused the event") {
        val fixture = seedProductTypeCreation()
        val eventId = eventIds(SOPT_CREATE).single()
        PostgresTestContainer.withConnection { conn ->
            conn.prepareStatement(
                "UPDATE flex.event SET recorded_by = (SELECT id FROM flex.identity WHERE party_id = ?) WHERE id = ?",
            ).use { stmt ->
                stmt.setLong(1, fixture.serviceProviderId)
                stmt.setLong(2, eventId)
                stmt.executeUpdate()
            }
        }

        handleAll().forEach { it.shouldBeRight() }

        notifiedParties(eventId).apply {
            shouldContain(fixture.systemOperatorId)
            shouldNotContain(fixture.serviceProviderId)
        }
    }

    test("marks the event as processed") {
        seedProductTypeCreation()
        val eventId = eventIds(SOPT_CREATE).single()

        handleAll().forEach { it.shouldBeRight() }

        isProcessed(eventId) shouldBe true
    }

    test("marks events of types without notifications as processed, without notifications") {
        val eventId = insertUnknownEvent()

        handleAll().forEach { it.shouldBeRight() }

        isProcessed(eventId) shouldBe true
        notifiedParties(eventId) shouldBe emptyList()
    }

    test("handling an event a second time does not create a second notification") {
        seedProductTypeCreation()
        val eventId = eventIds(SOPT_CREATE).single()
        handleAll().forEach { it.shouldBeRight() }
        val before = notifiedParties(eventId)

        handleAll().forEach { it.shouldBeRight() }

        notifiedParties(eventId) shouldBe before
    }
})
