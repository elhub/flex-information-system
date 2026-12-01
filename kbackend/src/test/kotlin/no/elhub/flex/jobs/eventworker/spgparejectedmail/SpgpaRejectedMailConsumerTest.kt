package no.elhub.flex.jobs.eventworker.spgparejectedmail

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import no.elhub.flex.MailpitTestContainer
import no.elhub.flex.jobs.eventworker.PartyRepositoryImpl
import no.elhub.flex.jobs.eventworker.consumer.Event
import no.elhub.flex.jobs.sendnoticemail.MailConfig
import no.elhub.flex.jobs.sendnoticemail.email.SmtpMailClient
import no.elhub.flex.shared.auth.FlexPrincipal
import no.elhub.flex.testutil.SeedScope
import no.elhub.flex.testutil.Triggers
import no.elhub.flex.testutil.seed
import no.elhub.flex.testutil.truncate
import java.time.OffsetDateTime

private val REJECTED_AT = OffsetDateTime.parse("2026-01-10T11:15:00Z")

/** Runs [SpgpaRejectedMailConsumer] with the real repository and SMTP client against Mailpit. */
class SpgpaRejectedMailConsumerTest : FunSpec({

    val config = MailConfig(
        host = MailpitTestContainer.host,
        port = MailpitTestContainer.smtpPort,
        from = "flex@example.com",
        startTls = false,
        dryRun = false,
    )
    val consumer = SpgpaRejectedMailConsumer(SpgpaRejectedRepositoryImpl(), PartyRepositoryImpl(), SmtpMailClient(config))

    beforeEach {
        MailpitTestContainer.clearMessages()
        truncate(
            "flex.service_providing_group_product_application",
            "flex.service_providing_group",
            "flex.party",
            "flex.entity",
        )
    }

    suspend fun handle(event: Event) = with(FlexPrincipal.internalEventNotification) { consumer.handle(event) }

    test("mails the SP members when the SO rejects the application") {
        val event = seedRejection(rejectedBySo = true, spEmails = listOf("a@example.com", "b@example.com"))

        consumer.handles(event) shouldBe true
        handle(event)

        val mails = MailpitTestContainer.messages()
        mails.flatMap { it.to }.sorted() shouldContainExactly listOf("a@example.com", "b@example.com")
        mails.forEach {
            it.subject shouldBe "Produktsøknad avslått i Statnetts fleksregister"
            it.html shouldContain "avslått"
        }
    }

    test("does not mail when the rejection was not made by the SO") {
        handle(seedRejection(rejectedBySo = false))

        MailpitTestContainer.messages().shouldBeEmpty()
    }

    test("does not mail when the status did not change") {
        handle(seedRejection(rejectedBySo = true, previousStatus = "rejected"))

        MailpitTestContainer.messages().shouldBeEmpty()
    }

    test("does not mail members of an inactive SP party") {
        handle(seedRejection(rejectedBySo = true, spStatus = "new"))

        MailpitTestContainer.messages().shouldBeEmpty()
    }

    test("does not handle other events") {
        val event = seedRejection(rejectedBySo = true)

        consumer.handles(event.copy(type = "no.elhub.flex.service_providing_group_product_application.create")) shouldBe false
        consumer.handles(event.copy(subjectId = null)) shouldBe false
    }
})

/**
 * Seeds an SPG product application that is rejected at [REJECTED_AT] and returns the update event of it.
 * Seeded without triggers, so the history and the audit columns are set explicitly.
 */
private fun seedRejection(
    rejectedBySo: Boolean,
    previousStatus: String = "requested",
    spEmails: List<String> = listOf("sp@example.com"),
    spStatus: String = "active",
): Event = seed(Triggers.OFF) {
    val sp = insertServiceProvider()
    execute("UPDATE flex.party SET status = ? WHERE id = ?", spStatus, sp)
    spEmails.forEach { insertPartyMember(sp, it) }
    val spg = insertServiceProvidingGroup(serviceProviderId = sp)
    val so = insertSystemOperator("SO")
    val other = insertSystemOperator("Other SO")
    val applicationId = insertServiceProvidingGroupProductApplication(spg, so.partyId, listOf(insertProductType()))
    val actorEid = if (rejectedBySo) so.principal.eid else other.principal.eid
    val identityId = recordRejection(applicationId, actorEid, previousStatus)
    Event(
        id = 1,
        type = "no.elhub.flex.service_providing_group_product_application.update",
        sourceId = spg,
        subjectId = applicationId,
        recordedAt = REJECTED_AT,
        recordedBy = identityId,
    )
}

/** Writes the history row for the previous version, then makes the current version the rejected one. */
private fun SeedScope.recordRejection(applicationId: Long, actorEid: String, previousStatus: String): Long {
    val table = "flex.service_providing_group_product_application"
    execute(
        "INSERT INTO ${table}_history (id, created_at, service_providing_group_id, procuring_system_operator_id, " +
            "product_type_ids, status, maximum_active_power_up, maximum_active_power_down, recorded_by, " +
            "record_time_range, replaced_by) " +
            "SELECT id, created_at, service_providing_group_id, procuring_system_operator_id, product_type_ids, ?, " +
            "maximum_active_power_up, maximum_active_power_down, 0, " +
            "tstzrange(?::timestamptz - interval '1 day', ?::timestamptz), 0 FROM $table WHERE id = ?",
        previousStatus,
        REJECTED_AT,
        REJECTED_AT,
        applicationId,
    )
    execute(
        "UPDATE $table SET status = 'rejected', " +
            "recorded_by = (SELECT id FROM flex.identity WHERE eid::text = ?), " +
            "record_time_range = tstzrange(?::timestamptz, NULL) WHERE id = ?",
        actorEid,
        REJECTED_AT,
        applicationId,
    )
    return identityId(actorEid)
}
