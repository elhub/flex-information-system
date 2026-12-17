package no.elhub.flex.api.validation

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.jsonObject
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationCreateRequest
import no.elhub.flex.api.model.dto.generated.models.ServiceProvidingGroupProductApplicationUpdateRequest

private fun json(text: String) = Json.parseToJsonElement(text).jsonObject

private fun create(text: String) = validateRequest(ServiceProvidingGroupProductApplicationCreateRequest.serializer(), json(text))

private fun update(text: String) = validateRequest(ServiceProvidingGroupProductApplicationUpdateRequest.serializer(), json(text))

private fun fcr(normal: String = """{"maximum_active_power_up": 12, "maximum_active_power_down": 12}""", email: String = "kari@example.org") = """
    {"automatic_frequency_containment": {
        "service_provider_contact_information": {"name": "Kari", "email": "$email"},
        "technical_contact_information": {"name": "Ola", "organization": "Example AS", "email": "ola@example.org", "phone_number": "+4798765432"},
        "limited_energy_reservoir": false, "variable_production_consumption": true,
        "planned_prequalification_test_date": "2026-12-01",
        "automatic_frequency_containment_normal": $normal}}
"""

class RequestValidationTest : FunSpec({
    test("a valid create request with application details has no problems") {
        create("""{"service_providing_group_id": 1, "procuring_system_operator_id": 2, "product_type_ids": [6], "application_details": ${fcr()}}""")
            .shouldBeEmpty()
    }

    test("fields that may be null accept null") {
        update("""{"additional_information": null, "ramping_capability": null, "application_details": null, "assessment_details": null}""")
            .shouldBeEmpty()
    }

    test("the technical contact needs all of its fields, and the phone numbers are checked") {
        val details = fcr().replace(""""organization": "Example AS", """, "")
        update("""{"application_details": $details}""").single() shouldContain "organization"
        val phone = fcr().replace("+4798765432", "12345")
        update("""{"application_details": $phone}""").single() shouldContain
            "application_details.automatic_frequency_containment.technical_contact_information.phone_number: must match"
    }

    test("required fields are required") {
        create("""{"service_providing_group_id": 1}""").single() shouldContain "procuring_system_operator_id"
    }

    test("unknown fields and values of the wrong type are rejected, also inside the details") {
        update("""{"unknown": 1}""") shouldBe listOf("unknown is not a field of the resource")
        update("""{"application_details": {"unknown_group": {}}}""").single() shouldContain "unknown_group"
        update("""{"ramping_capability": "sometimes"}""").single() shouldContain "sometimes"
        update("""{"product_type_ids": "6"}""").single().isNotEmpty() shouldBe true
    }

    test("the annotations of the generated models are checked, also in nested objects") {
        update("""{"application_details": ${fcr(email = "kari")}}""").single() shouldContain
            "application_details.automatic_frequency_containment.service_provider_contact_information.email: must match"
        val negative = fcr(normal = """{"maximum_active_power_up": -1, "maximum_active_power_down": 1}""")
        update("""{"application_details": $negative}""").single() shouldContain
            "application_details.automatic_frequency_containment.automatic_frequency_containment_normal.maximum_active_power_up:"
        update("""{"additional_information": "${"x".repeat(513)}"}""").single() shouldContain "additional_information: size must be between 0 and 512"
    }
})
