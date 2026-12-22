package no.elhub.flex.api.serviceprovidinggroupproductapplication

import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import io.ktor.http.HttpStatusCode
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.add
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import kotlinx.serialization.json.putJsonArray
import no.elhub.flex.ApiSpec
import no.elhub.flex.api.model.dto.generated.models.ErrorMessage
import no.elhub.flex.api.model.dto.generated.models.ServiceProviderProductApplicationStatus
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationResponse
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupStatus
import no.elhub.flex.api.serviceprovidinggroup.productapplication.ApplicationProductType
import no.elhub.flex.api.serviceprovidinggroup.productapplication.ProductGroup
import no.elhub.flex.testutil.SeedScope
import no.elhub.flex.testutil.TestPartyRole
import no.elhub.flex.testutil.Triggers
import no.elhub.flex.testutil.seed
import no.elhub.flex.testutil.truncate
import no.elhub.flex.token
import java.math.BigDecimal

private const val PATH = "/service_providing_group_product_application"

private fun json(text: String): JsonObject = Json.parseToJsonElement(text) as JsonObject

private fun fcrDetails(normal: String = """{"maximum_active_power_up": 12, "maximum_active_power_down": 12}""", disturbance: String? = null) = json(
    """
    {
      "additional_information": "Weekdays only",
      "${ProductGroup.FCR.id}": {
        "service_provider_contact_information": {"name": "Kari Nordmann", "email": "kari.nordmann@example.org"},
        "technical_contact_information": {
          "name": "Ola Nordmann",
          "organisation": "Example AS",
          "email": "ola.nordmann@example.org"
        },
        "limited_energy_reservoir": false,
        "variable_production_consumption": true,
        "planned_prequalification_test_date": "2026-12-01",
        "${ApplicationProductType.FCR_NORMAL.businessId}": $normal
        ${disturbance?.let { """, "${ApplicationProductType.FCR_DISTURBANCE.businessId}": $it""" } ?: ""}
      }
    }
    """,
)

private val mfrrDetails = json(
    """
    {
      "additional_information": "Weekdays only",
      "${ProductGroup.MFRR.id}": {"${ApplicationProductType.MFRR.businessId}": {
        "maximum_active_power_up": 150.5,
        "maximum_active_power_down": 100,
        "ramping_capability": "partial",
        "ramping_description": "One by one"
      }}
    }
    """,
)

private val mfrrLegacy = arrayOf<Pair<String, JsonElement>>(
    "maximum_active_power_up" to JsonPrimitive(BigDecimal("150.5")),
    "maximum_active_power_down" to JsonPrimitive(100),
    "ramping_capability" to JsonPrimitive("partial"),
    "ramping_description" to JsonPrimitive("One by one"),
)

private data class Seeded(val sp: Long, val so: Long, val group: Long, val productTypes: Map<String, Long>)

/** Seeds an active group of [sp] with the product types, which are active for the system operator and qualified. */
private fun SeedScope.seedGroup(sp: Long, so: Long, businessIds: List<String>): Seeded {
    val group = insertServiceProvidingGroup(sp, status = ServiceProvidingGroupStatus.ACTIVE)
    val productTypes = businessIds.associateWith { insertProductType(businessId = it, productGroup = ApplicationProductType.of(it)?.group?.id ?: it) }
    productTypes.values.forEach { insertSystemOperatorProductType(so, it) }
    insertServiceProviderProductApplication(sp, so, productTypes.values.toList(), ServiceProviderProductApplicationStatus.QUALIFIED)
    return Seeded(sp, so, group, productTypes)
}

private fun create(seeded: Seeded, vararg extra: Pair<String, JsonElement>, productTypes: List<String> = seeded.productTypes.keys.toList()) = buildJsonObject {
    put("service_providing_group_id", seeded.group)
    put("procuring_system_operator_id", seeded.so)
    putJsonArray("product_type_ids") { productTypes.forEach { add(seeded.productTypes.getValue(it)) } }
    extra.forEach { [name, value] -> put(name, value) }
}

class ServiceProvidingGroupProductApplicationDetailsApiTest :
    ApiSpec({
        beforeEach {
            truncate(
                "flex.service_providing_group",
                "flex.service_providing_group_product_application_history",
                "flex.service_provider_product_application",
                "flex.product_type",
                "flex.party",
                "flex.entity",
            )
        }

        context("an FCR application") {
            test("a service provider can apply for FCR-N and FCR-D with details, and the deprecated fields stay empty") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.FCR_NORMAL.businessId, ApplicationProductType.FCR_DISTURBANCE.businessId)) }
                val details = fcrDetails(disturbance = """{"maximum_active_power_up": 8, "maximum_active_power_down": 0}""")

                val response = api.post(PATH, sp.token(), create(seeded, "application_details" to details))

                response.status shouldBe HttpStatusCode.Created
                val application = response.body<ServiceProvidingGroupProductApplicationResponse>()
                application.applicationDetails!!.automaticFrequencyContainment!!.automaticFrequencyContainmentDisturbance!!.maximumActivePowerUp shouldBe BigDecimal("8")
                application.maximumActivePowerUp shouldBe null
            }

            test("a service provider can apply for FCR-D alone") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.FCR_DISTURBANCE.businessId)) }
                val details = json(
                    """{"automatic_frequency_containment": {
                        "service_provider_contact_information": {"name": "Kari", "email": "kari@example.org"},
                                "technical_contact_information": {"name": "Ola", "organisation": "Example AS", "email": "ola@example.org"},
                        "limited_energy_reservoir": true, "variable_production_consumption": false,
                        "planned_prequalification_test_date": "2026-12-01",
                        "${ApplicationProductType.FCR_DISTURBANCE.businessId}": {"maximum_active_power_up": 8, "maximum_active_power_down": 0}}}""",
                )

                api.post(PATH, sp.token(), create(seeded, "application_details" to details)).status shouldBe HttpStatusCode.Created
            }

            // SPGPA-VAL013
            test("cannot apply without details") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.FCR_NORMAL.businessId)) }

                api.post(PATH, sp.token(), create(seeded)).status shouldBe HttpStatusCode.BadRequest
            }

            // SPGPA-VAL013
            test("cannot apply with an unknown field in the details") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.FCR_NORMAL.businessId)) }

                api.post(PATH, sp.token(), create(seeded, "application_details" to JsonObject(fcrDetails() + ("unknown" to json("{}"))))).status shouldBe
                    HttpStatusCode.BadRequest
            }

            // SPGPA-VAL013
            test("cannot apply for FCR-N with details for an FCR-D product type that was not applied for") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.FCR_NORMAL.businessId)) }
                val withDisturbance = fcrDetails(disturbance = """{"maximum_active_power_up": 1, "maximum_active_power_down": 1}""")
                val response = api.post(PATH, sp.token(), create(seeded, "application_details" to withDisturbance))
                response.status shouldBe HttpStatusCode.BadRequest
                response.body<ErrorMessage>().message shouldContain "SPGPA-VAL013"
            }

            // SPGPA-VAL013
            test("cannot apply for FCR-N with different power up and down") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.FCR_NORMAL.businessId)) }
                val details = fcrDetails(normal = """{"maximum_active_power_up": 12, "maximum_active_power_down": 10}""")

                val response = api.post(PATH, sp.token(), create(seeded, "application_details" to details))

                response.status shouldBe HttpStatusCode.BadRequest
                response.body<ErrorMessage>().message shouldContain "must be equal"
            }

            // SPGPA-VAL013
            test("cannot use the deprecated fields") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.FCR_NORMAL.businessId)) }

                val response = api.post(PATH, sp.token(), create(seeded, *mfrrLegacy))

                response.status shouldBe HttpStatusCode.BadRequest
                response.body<ErrorMessage>().message shouldContain "can only be used for mFRR"
            }
        }

        // SPGPA-VAL012
        context("the combination of product types") {
            test("cannot be FCR with another product type") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.FCR_NORMAL.businessId, ApplicationProductType.MFRR.businessId)) }

                val response = api.post(PATH, sp.token(), create(seeded, "application_details" to fcrDetails()))

                response.status shouldBe HttpStatusCode.BadRequest
                response.body<ErrorMessage>().message shouldContain "SPGPA-VAL012"
            }

            test("cannot be several product types that cannot be applied for") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf("manual_congestion", "manual_voltage")) }

                val response = api.post(PATH, sp.token(), create(seeded, *mfrrLegacy))

                response.status shouldBe HttpStatusCode.BadRequest
                response.body<ErrorMessage>().message shouldContain "SPGPA-VAL012"
            }

            test("cannot be a single product type that cannot be applied for") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf("manual_congestion")) }

                val response = api.post(PATH, sp.token(), create(seeded, *mfrrLegacy))

                response.status shouldBe HttpStatusCode.BadRequest
                response.body<ErrorMessage>().message shouldContain "SPGPA-VAL012"
            }
        }

        context("an mFRR application") {
            test("sent in the old format keeps the deprecated fields and gets application details") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.MFRR.businessId)) }

                val response = api.post(PATH, sp.token(), create(seeded, *mfrrLegacy, "additional_information" to JsonPrimitive("Weekdays only")))

                response.status shouldBe HttpStatusCode.Created
                val application = response.body<ServiceProvidingGroupProductApplicationResponse>()
                application.maximumActivePowerUp shouldBe BigDecimal("150.5")
                application.rampingDescription shouldBe "One by one"
                val section = application.applicationDetails!!.manualFrequencyRestoration!!.manualFrequencyRestoration!!
                section.maximumActivePowerUp shouldBe BigDecimal("150.5")
                application.applicationDetails!!.additionalInformation shouldBe "Weekdays only"
            }

            test("sent in the new format is stored in the application details only") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.MFRR.businessId)) }

                val response = api.post(PATH, sp.token(), create(seeded, "application_details" to mfrrDetails))

                response.status shouldBe HttpStatusCode.Created
                val application = response.body<ServiceProvidingGroupProductApplicationResponse>()
                application.applicationDetails!!.manualFrequencyRestoration!!.manualFrequencyRestoration!!.rampingCapability.value shouldBe "partial"
                application.maximumActivePowerUp shouldBe null
                application.rampingCapability shouldBe null
                application.additionalInformation shouldBe null
            }

            test("cannot be sent in both formats") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.MFRR.businessId)) }

                val response = api.post(PATH, sp.token(), create(seeded, "application_details" to mfrrDetails, *mfrrLegacy))

                response.status shouldBe HttpStatusCode.BadRequest
                response.body<ErrorMessage>().message shouldContain "cannot be used together with application_details"
            }

            test("updated in the old format keeps its details complete, and updated in the new format clears the deprecated fields") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertParty(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so, listOf(ApplicationProductType.MFRR.businessId)) }
                val id = api.post(PATH, sp.token(), create(seeded, *mfrrLegacy)).body<ServiceProvidingGroupProductApplicationResponse>().id

                val old = api.patch("$PATH/$id", sp.token(), buildJsonObject { put("maximum_active_power_up", 200) })

                old.status shouldBe HttpStatusCode.OK
                val section = old.body<ServiceProvidingGroupProductApplicationResponse>().applicationDetails!!.manualFrequencyRestoration!!.manualFrequencyRestoration!!
                section.maximumActivePowerUp shouldBe BigDecimal("200")
                section.rampingDescription shouldBe "One by one"

                val new = api.patch("$PATH/$id", sp.token(), buildJsonObject { put("application_details", mfrrDetails) })

                new.status shouldBe HttpStatusCode.OK
                val application = new.body<ServiceProvidingGroupProductApplicationResponse>()
                application.maximumActivePowerUp shouldBe null
                application.rampingDescription shouldBe null
                application.applicationDetails!!.manualFrequencyRestoration!!.manualFrequencyRestoration!!.maximumActivePowerUp shouldBe BigDecimal("150.5")
            }
        }

        context("the assessment details") {
            test("are written by the procuring system operator, and not by the service provider") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertActor(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so.partyId!!, listOf(ApplicationProductType.FCR_NORMAL.businessId, ApplicationProductType.FCR_DISTURBANCE.businessId)) }
                val details = fcrDetails(disturbance = """{"maximum_active_power_up": 8, "maximum_active_power_down": 0}""")
                val id = api.post(PATH, sp.token(), create(seeded, "application_details" to details)).body<ServiceProvidingGroupProductApplicationResponse>().id
                val assessment = json(
                    """{"automatic_frequency_containment": {
                        "${ApplicationProductType.FCR_NORMAL.businessId}": {"maximum_active_power_up": 9, "maximum_active_power_down": 9},
                        "${ApplicationProductType.FCR_DISTURBANCE.businessId}": {"maximum_active_power_up": 7, "maximum_active_power_down": 0}}}""",
                )

                api.patch("$PATH/$id", sp.token(), buildJsonObject { put("assessment_details", assessment) }).status shouldBe HttpStatusCode.InternalServerError
                val response = api.patch("$PATH/$id", so.token(), buildJsonObject { put("assessment_details", assessment) })

                response.status shouldBe HttpStatusCode.OK
                response.body<ServiceProvidingGroupProductApplicationResponse>().assessmentDetails!!
                    .automaticFrequencyContainment!!.automaticFrequencyContainmentNormal!!.maximumActivePowerUp shouldBe BigDecimal("9")
            }

            // SPGPA-VAL013
            test("must have a section for each product type applied for, and no others") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertActor(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so.partyId!!, listOf(ApplicationProductType.FCR_NORMAL.businessId)) }
                val id = api.post(PATH, sp.token(), create(seeded, "application_details" to fcrDetails())).body<ServiceProvidingGroupProductApplicationResponse>().id
                val onlyDisturbance = json("""{"automatic_frequency_containment": {"${ApplicationProductType.FCR_DISTURBANCE.businessId}": {"maximum_active_power_up": 7, "maximum_active_power_down": 0}}}""")

                val response = api.patch("$PATH/$id", so.token(), buildJsonObject { put("assessment_details", onlyDisturbance) })

                response.status shouldBe HttpStatusCode.BadRequest
                response.body<ErrorMessage>().message shouldContain "assessment_details is required for product type ${ApplicationProductType.FCR_NORMAL.businessId}"
            }

            // SPGPA-VAL014
            test("are required to set the status to prequalified, for the product types that have an assessment") {
                val sp = seed { insertActor(TestPartyRole.SP) }
                val so = seed { insertActor(TestPartyRole.SO) }
                val seeded = seed(Triggers.OFF) { seedGroup(sp.partyId!!, so.partyId!!, listOf(ApplicationProductType.FCR_NORMAL.businessId)) }
                val id = api.post(PATH, sp.token(), create(seeded, "application_details" to fcrDetails())).body<ServiceProvidingGroupProductApplicationResponse>().id
                val assessment = json("""{"automatic_frequency_containment": {"${ApplicationProductType.FCR_NORMAL.businessId}": {"maximum_active_power_up": 9, "maximum_active_power_down": 9}}}""")
                val prequalify = buildJsonObject {
                    put("status", "prequalified")
                    put("prequalified_at", "2026-01-01T00:00:00Z")
                    put("complete_at", "2026-01-01T00:00:00Z")
                }

                val without = api.patch("$PATH/$id", so.token(), prequalify)
                without.status shouldBe HttpStatusCode.BadRequest
                without.body<ErrorMessage>().message shouldContain "SPGPA-VAL014"

                api.patch(
                    "$PATH/$id",
                    so.token(),
                    buildJsonObject {
                        prequalify.forEach { [key, value] -> put(key, value) }
                        put("assessment_details", assessment)
                    },
                ).status shouldBe HttpStatusCode.OK

                // an application that is prequalified can get its assessment later, without sending the status
                api.patch("$PATH/$id", so.token(), buildJsonObject { put("assessment_details", assessment) }).status shouldBe HttpStatusCode.OK
            }
        }
    })
