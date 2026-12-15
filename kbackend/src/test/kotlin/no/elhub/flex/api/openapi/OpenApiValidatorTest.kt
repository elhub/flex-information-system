package no.elhub.flex.api.openapi

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.string.shouldContain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject

private const val CREATE = "service_providing_group_product_application_create_request"
private const val UPDATE = "service_providing_group_product_application_update_request"

private fun json(text: String) = Json.parseToJsonElement(text).jsonObject

private fun fcr(normal: String = """{"maximum_active_power_up": 12, "maximum_active_power_down": 12}""", contact: String = "Kari") = """
    {"automatic_frequency_containment": {
        "service_provider_contact_information": "$contact", "technical_contact_information": "Ola",
        "limited_energy_reservoir": false, "variable_production_consumption": true,
        "planned_prequalification_test_date": "2026-12-01",
        "automatic_frequency_containment_normal": $normal}}
"""

class OpenApiValidatorTest : FunSpec({
    val validator = OpenApiValidator.data

    test("a valid create request with application details has no errors") {
        val body = json("""{"service_providing_group_id": 1, "procuring_system_operator_id": 2, "product_type_ids": [6], "application_details": ${fcr()}}""")

        validator.validate(CREATE, body).shouldBeEmpty()
    }

    test("nullable fields accept null, also enums and details") {
        val body = json("""{"ramping_capability": null, "additional_information": null, "application_details": null, "assessment_details": null}""")

        validator.validate(UPDATE, body).shouldBeEmpty()
    }

    test("required fields are required") {
        validator.validate(CREATE, json("""{"service_providing_group_id": 1}""")) shouldHaveSize 2
    }

    test("unknown fields are rejected, also inside the details") {
        validator.validate(UPDATE, json("""{"unknown": 1}""")).single() shouldContain "unknown is not a field"
        validator.validate(UPDATE, json("""{"application_details": {"unknown_group": {}}}""")).single() shouldContain "unknown_group"
    }

    test("the constraints of the details are checked") {
        val tooPrecise = fcr(normal = """{"maximum_active_power_up": 1.0001, "maximum_active_power_down": 1.0001}""")
        validator.validate(UPDATE, json("""{"application_details": $tooPrecise}""")) shouldHaveSize 2

        val negative = fcr(normal = """{"maximum_active_power_up": -1, "maximum_active_power_down": 1}""")
        validator.validate(UPDATE, json("""{"application_details": $negative}""")).single() shouldContain
            "application_details.automatic_frequency_containment.automatic_frequency_containment_normal.maximum_active_power_up"

        validator.validate(UPDATE, json("""{"application_details": ${fcr(contact = "")}}""")).single() shouldContain
            "service_provider_contact_information"

        val missing = fcr(normal = """{"maximum_active_power_up": 1}""")
        validator.validate(UPDATE, json("""{"application_details": $missing}""")).single() shouldContain "maximum_active_power_down"
    }

    test("decimals within the precision are accepted") {
        val precise = fcr(normal = """{"maximum_active_power_up": 150.123, "maximum_active_power_down": 150.123}""")

        validator.validate(UPDATE, json("""{"application_details": $precise}""")).shouldBeEmpty()
    }
})
