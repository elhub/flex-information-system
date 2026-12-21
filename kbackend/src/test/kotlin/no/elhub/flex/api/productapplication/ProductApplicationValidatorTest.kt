package no.elhub.flex.api.productapplication

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull

private val fcrNormal = ProductTypeRef(1, "automatic_frequency_containment_normal", "automatic_frequency_containment")
private val fcrDisturbance = ProductTypeRef(2, "automatic_frequency_containment_disturbance", "automatic_frequency_containment")
private val mfrr = ProductTypeRef(3, "manual_frequency_restoration", "manual_frequency_restoration")
private val congestion = ProductTypeRef(4, "manual_congestion", "manual_congestion")
private val voltage = ProductTypeRef(5, "manual_voltage", "manual_voltage")

private fun power(up: Int, down: Int) = """{"maximum_active_power_up": $up, "maximum_active_power_down": $down}"""

private fun fcr(
    normal: String? = power(12, 12),
    disturbance: String? = null,
    serviceProviderContact: String? = """{"name": "Kari", "email": "kari@example.org"}""",
    technicalContact: String =
        """{"name": "Ola", "organisation": "Example AS", "email": "ola@example.org"}""",
) = Json.parseToJsonElement(
    listOfNotNull(
        serviceProviderContact?.let { """"service_provider_contact_information": $it""" },
        """"technical_contact_information": $technicalContact""",
        """"limited_energy_reservoir": false, "variable_production_consumption": true""",
        """"planned_prequalification_test_date": "2026-12-01"""",
        normal?.let { """"automatic_frequency_containment_normal": $it""" },
        disturbance?.let { """"automatic_frequency_containment_disturbance": $it""" },
    ).joinToString(prefix = """{"automatic_frequency_containment": {""", postfix = "}}"),
)

class ProductApplicationValidatorTest : FunSpec({
    context("the combination of product types") {
        test("can be a single product type, FCR-N with FCR-D, or a subset of it") {
            listOf(listOf(mfrr), listOf(congestion), listOf(fcrNormal), listOf(fcrDisturbance), listOf(fcrNormal, fcrDisturbance))
                .forEach { ProductApplicationValidator.validateCombination(it).shouldBeEmpty() }
        }

        test("cannot be any other set of several product types") {
            listOf(listOf(fcrNormal, mfrr), listOf(congestion, voltage), listOf(fcrDisturbance, mfrr)).forEach {
                ProductApplicationValidator.validateCombination(it).map { v -> v.rule } shouldBe listOf(VAL012)
            }
        }

        test("cannot have duplicates") {
            ProductApplicationValidator.validateCombination(listOf(fcrNormal, fcrNormal)).map { it.message } shouldBe
                listOf("product_type_ids must not contain duplicates")
        }
    }

    context("the application details") {
        test("of FCR-N and FCR-D are valid with a section for each") {
            val details = fcr(disturbance = power(8, 0))

            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal, fcrDisturbance), details).shouldBeEmpty()
        }

        test("are required for product types with a section, and not allowed for others") {
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal), null) shouldHaveSize 1
            ProductApplicationValidator.validateApplicationDetails(listOf(congestion), null).shouldBeEmpty()
            ProductApplicationValidator.validateApplicationDetails(listOf(congestion), fcr()).map { it.message } shouldBe
                listOf("application_details.automatic_frequency_containment is not allowed without a product type of the group")
        }

        test("need a section for the product types applied for, and no others") {
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal, fcrDisturbance), fcr()).map { it.message } shouldBe
                listOf("application_details.automatic_frequency_containment.automatic_frequency_containment_disturbance is required for product type automatic_frequency_containment_disturbance")
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal), fcr(disturbance = power(1, 1))).map { it.message } shouldBe
                listOf("application_details.automatic_frequency_containment.automatic_frequency_containment_disturbance is not allowed without product type automatic_frequency_containment_disturbance")
        }

        test("need all fields of the service provider contact and of the fields of the technical contact") {
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal), fcr(serviceProviderContact = """{"name": "Kari"}""")).single().message shouldContain "ContactInformation"
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal), fcr(serviceProviderContact = null)).single().message shouldContain "service_provider_contact_information' is required"
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal), fcr(technicalContact = """{"name": "Ola"}""")).single().message shouldContain "TechnicalContactInformation"
        }

        test("need the same power up and down for FCR-N, and not for FCR-D") {
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal), fcr(normal = power(12, 10))).single().message shouldContain "must be equal"
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrDisturbance), fcr(normal = null, disturbance = power(12, 0))).shouldBeEmpty()
        }
    }

    context("the assessment details") {
        test("are optional, and need a section for each product type with an assessment") {
            ProductApplicationValidator.validateAssessmentDetails(listOf(fcrNormal), null).shouldBeEmpty()
            ProductApplicationValidator.validateAssessmentDetails(listOf(fcrNormal, fcrDisturbance), assessmentOf(power(9, 9), power(7, 0))).shouldBeEmpty()
            ProductApplicationValidator.validateAssessmentDetails(listOf(fcrNormal, fcrDisturbance), assessmentOf(power(9, 9), null)).single().message shouldContain "is required"
            ProductApplicationValidator.validateAssessmentDetails(listOf(fcrNormal), assessmentOf(power(9, 8), null)).single().message shouldContain "must be equal"
        }

        test("are not allowed for product types without an assessment") {
            ProductApplicationValidator.validateAssessmentDetails(listOf(mfrr), assessmentOf(power(1, 1), null)).single().message shouldContain "is not allowed"
        }

        test("are required to be prequalified for the product types that have an assessment") {
            ProductApplicationValidator.validateAssessmentRequired(listOf(fcrNormal), null).single().rule shouldBe VAL014
            ProductApplicationValidator.validateAssessmentRequired(listOf(fcrNormal, fcrDisturbance), JsonNull).single().message shouldContain
                "is required for product type automatic_frequency_containment_normal, automatic_frequency_containment_disturbance"
            ProductApplicationValidator.validateAssessmentRequired(listOf(fcrNormal), assessmentOf(power(9, 9), null)).shouldBeEmpty()
            ProductApplicationValidator.validateAssessmentRequired(listOf(mfrr), null).shouldBeEmpty()
        }
    }
})

private fun assessmentOf(normal: String?, disturbance: String?) = Json.parseToJsonElement(
    listOfNotNull(
        normal?.let { """"automatic_frequency_containment_normal": $it""" },
        disturbance?.let { """"automatic_frequency_containment_disturbance": $it""" },
    ).joinToString(prefix = """{"automatic_frequency_containment": {""", postfix = "}}"),
)
