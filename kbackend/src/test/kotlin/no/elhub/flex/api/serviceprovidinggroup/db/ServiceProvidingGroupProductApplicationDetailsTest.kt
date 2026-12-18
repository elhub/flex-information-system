package no.elhub.flex.api.serviceprovidinggroup.db

import io.kotest.assertions.throwables.shouldThrow
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import no.elhub.flex.PostgresTestContainer
import no.elhub.flex.testutil.Triggers
import no.elhub.flex.testutil.seed
import java.sql.SQLException

private const val CHECK_VIOLATION = "23514"

private data class SeededGroup(val groupId: Long, val systemOperatorId: Long, val productTypeId: Long)

/**
 * The maximum active power is deprecated and moves to the application details, so it is only required as long as
 * the application has no details.
 */
class ServiceProvidingGroupProductApplicationDetailsTest : FunSpec({

    test("an application needs either the maximum active power or application details") {
        val seeded = seedGroup()

        val error = shouldThrow<SQLException> { insertApplication(seeded, power = null, details = null) }

        error.sqlState shouldBe CHECK_VIOLATION
    }

    test("an application with application details needs no maximum active power") {
        val seeded = seedGroup()

        insertApplication(seeded, power = null, details = """{"additional_information": "text"}""")
    }

    test("the details must be objects") {
        val seeded = seedGroup()

        shouldThrow<SQLException> { insertApplication(seeded, power = 1, details = "[]") }.sqlState shouldBe CHECK_VIOLATION
        shouldThrow<SQLException> { insertApplication(seeded, power = 1, details = null, assessment = "[]") }.sqlState shouldBe CHECK_VIOLATION
    }
})

private fun seedGroup(): SeededGroup =
    seed(Triggers.OFF) {
        val serviceProviderId = insertServiceProvider()
        val groupId = insertServiceProvidingGroup(serviceProviderId = serviceProviderId)
        val pso = insertSystemOperator("PSO")
        SeededGroup(groupId, pso.partyId, insertProductType())
    }

private fun insertApplication(seeded: SeededGroup, power: Int?, details: String?, assessment: String? = null) {
    PostgresTestContainer.withConnection { conn ->
        conn.autoCommit = false
        conn.createStatement().use {
            it.execute("SELECT flex.set_entity_party_identity(0, 0, 0)")
            it.execute("SELECT public.disable_triggers()")
        }
        conn.prepareStatement(
            "INSERT INTO flex.service_providing_group_product_application " +
                "(service_providing_group_id, procuring_system_operator_id, product_type_ids, " +
                "maximum_active_power_up, maximum_active_power_down, application_details, assessment_details) " +
                "VALUES (?, ?, ARRAY[?]::bigint[], ?, ?, ?::jsonb, ?::jsonb)",
        ).use { stmt ->
            stmt.setLong(1, seeded.groupId)
            stmt.setLong(2, seeded.systemOperatorId)
            stmt.setLong(3, seeded.productTypeId)
            stmt.setObject(4, power)
            stmt.setObject(5, power)
            stmt.setString(6, details)
            stmt.setString(7, assessment)
            stmt.executeUpdate()
        }
        conn.commit()
    }
}
