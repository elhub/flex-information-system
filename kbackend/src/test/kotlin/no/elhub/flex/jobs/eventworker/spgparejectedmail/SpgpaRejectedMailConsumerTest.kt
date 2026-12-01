package no.elhub.flex.jobs.eventworker.spgparejectedmail

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import no.elhub.flex.MailpitTestContainer
import no.elhub.flex.PostgresTestContainer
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

    test("mails the members from the time of the event, not from when the event is handled") {
        val event = seedRejection(
            rejectedBySo = true,
            spEmails = listOf("member@example.com"),
            joinedAfter = listOf("new@example.com"),
            leftAfter = listOf("left@example.com"),
        )

        handle(event)

        MailpitTestContainer.messages().flatMap { it.to }.sorted() shouldContainExactly
            listOf("left@example.com", "member@example.com")
    }

    test("does not handle an update that did not change the status") {
        val event = seedRejection(rejectedBySo = true, updatedFields = listOf("additional_information"))

        consumer.handles(event) shouldBe false
    }

    test("mails once when the application is also edited in the transaction that rejected it") {
        val events = seedRejectionAndEditInOneTransaction()

        events.size shouldBe 2
        events.filter(consumer::handles).forEach { handle(it) }

        MailpitTestContainer.messages().flatMap { it.to } shouldContainExactly listOf("sp@example.com")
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
    joinedAfter: List<String> = emptyList(),
    leftAfter: List<String> = emptyList(),
    updatedFields: List<String> = listOf("status"),
): Event = seed(Triggers.OFF) {
    val sp = insertServiceProvider()
    execute("UPDATE flex.party SET status = ? WHERE id = ?", spStatus, sp)
    spEmails.forEach { insertPartyMember(sp, it) }
    execute("UPDATE flex.party SET record_time_range = tstzrange(?::timestamptz - interval '1 day', NULL) WHERE id = ?", REJECTED_AT, sp)
    execute(
        "UPDATE flex.party_membership SET record_time_range = tstzrange(?::timestamptz - interval '1 day', NULL) " +
            "WHERE party_id = ?",
        REJECTED_AT,
        sp,
    )
    joinedAfter.forEach {
        insertPartyMember(sp, it)
        execute(
            "UPDATE flex.party_membership SET record_time_range = tstzrange(?::timestamptz + interval '1 hour', NULL) " +
                "WHERE entity_id = (SELECT id FROM flex.entity WHERE business_id = ?)",
            REJECTED_AT,
            it,
        )
    }
    leftAfter.forEach { leaveAfterRejection(sp, it) }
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
        updatedFields = updatedFields,
    )
}

/**
 * Seeds an application, then rejects and edits it in one transaction as the SO. Returns the update events that
 * this causes. The data is set up with the triggers off, but the rejection and the edit run with the audit and
 * event triggers on, so the events and the history are the real ones: both updates share one version.
 */
private fun seedRejectionAndEditInOneTransaction(): List<Event> {
    // setup without triggers, to skip the validation rules of creating the data
    val (applicationId, so) = seed(Triggers.OFF) {
        val sp = insertServiceProvider()
        execute("UPDATE flex.party SET status = 'active' WHERE id = ?", sp)
        insertPartyMember(sp, "sp@example.com")
        val spg = insertServiceProvidingGroup(serviceProviderId = sp)
        execute("UPDATE flex.service_providing_group SET status = 'active' WHERE id = ?", spg)
        val so = insertSystemOperator("SO")
        val productType = insertProductType()
        insertSystemOperatorProductType(so.partyId, productType)
        insertServiceProvidingGroupProductApplication(spg, so.partyId, listOf(productType)) to so
    }
    seed {
        val table = "flex.service_providing_group_product_application"
        // the check of the SP qualification refuses updates here and is not what is tested; the other triggers stay on
        execute("ALTER TABLE $table DISABLE TRIGGER service_providing_group_product_application_sp_qualified_insert")
        val identityId = identityId(so.principal.eid)
        execute("DO \$\$ BEGIN PERFORM flex.set_entity_party_identity(${so.entityId}, ${so.partyId}, $identityId); END \$\$")
        execute("UPDATE flex.service_providing_group_product_application SET status = 'rejected' WHERE id = ?", applicationId)
        execute(
            "UPDATE flex.service_providing_group_product_application SET additional_information = 'edited' WHERE id = ?",
            applicationId,
        )
        execute("ALTER TABLE $table ENABLE TRIGGER service_providing_group_product_application_sp_qualified_insert")
    }
    return PostgresTestContainer.withConnection { conn ->
        conn.prepareStatement(
            "SELECT id, type::text, source_id, subject_id, lower(record_time_range), recorded_by, " +
                "ARRAY(SELECT jsonb_array_elements_text(data -> 'updated_fields'))::text[] " +
                "FROM flex.event WHERE type::text = 'no.elhub.flex.service_providing_group_product_application.update' " +
                "AND subject_id = ? ORDER BY id",
        ).use { stmt ->
            stmt.setLong(1, applicationId)
            stmt.executeQuery().use { rs ->
                generateSequence { if (rs.next()) rs else null }.map {
                    Event(
                        id = rs.getLong(1),
                        type = rs.getString(2),
                        sourceId = rs.getLong(3),
                        subjectId = rs.getLong(4),
                        recordedAt = rs.getObject(5, OffsetDateTime::class.java),
                        recordedBy = rs.getLong(6),
                        updatedFields = (rs.getArray(7).array as Array<*>).map { it.toString() },
                    )
                }.toList()
            }
        }
    }
}

/** Makes the member leave after the rejection, so that the membership is only in the history. */
private fun SeedScope.leaveAfterRejection(partyId: Long, email: String) {
    insertPartyMember(partyId, email)
    val member = "FROM flex.party_membership WHERE party_id = ? AND entity_id = (SELECT id FROM flex.entity WHERE business_id = ?)"
    execute(
        "INSERT INTO flex.party_membership_history (id, party_id, entity_id, scopes, recorded_by, record_time_range, replaced_by) " +
            "SELECT id, party_id, entity_id, scopes, 0, " +
            "tstzrange(?::timestamptz - interval '1 day', ?::timestamptz + interval '1 hour'), 0 $member",
        REJECTED_AT,
        REJECTED_AT,
        partyId,
        email,
    )
    execute("DELETE $member", partyId, email)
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
