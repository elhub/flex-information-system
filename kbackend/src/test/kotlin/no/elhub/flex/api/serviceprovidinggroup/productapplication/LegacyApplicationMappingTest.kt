package no.elhub.flex.api.serviceprovidinggroup.productapplication

import arrow.core.Either
import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject

private val fcrNormal = ProductTypeRef(1, "automatic_frequency_containment_normal", "automatic_frequency_containment")
private val mfrr = ProductTypeRef(3, "manual_frequency_restoration", "manual_frequency_restoration")
private val congestion = ProductTypeRef(4, "manual_congestion", "manual_congestion")

private fun json(text: String) = Json.parseToJsonElement(text) as JsonObject

private val legacyBody = """
    "maximum_active_power_up": 150.5, "maximum_active_power_down": 100,
    "ramping_capability": "partial", "ramping_description": "One by one"
"""

private val mfrrDetails = """
    {"manual_frequency_restoration": {"manual_frequency_restoration": {
        "maximum_active_power_up": 150.5, "maximum_active_power_down": 100,
        "ramping_capability": "partial", "ramping_description": "One by one"}}}
"""

private fun JsonObject.details() = this["application_details"] as JsonObject

class LegacyApplicationMappingTest : FunSpec({
    test("an mFRR application in the old format keeps the deprecated fields and gets application details") {
        val body = json("""{$legacyBody, "additional_information": "Text"}""")

        val mapped = LegacyApplicationMapping.apply(body, null, listOf(mfrr)).shouldBeRight()

        mapped["maximum_active_power_up"].toString() shouldBe "150.5"
        mapped.details() shouldBe json(
            """{"additional_information": "Text", "manual_frequency_restoration": {"manual_frequency_restoration": {
                "maximum_active_power_up": 150.5, "maximum_active_power_down": 100,
                "ramping_capability": "partial", "ramping_description": "One by one"}}}""",
        )
    }

    test("an mFRR application in the new format is stored in the application details only") {
        val body = json("""{"application_details": $mfrrDetails}""")

        LegacyApplicationMapping.apply(body, null, listOf(mfrr)) shouldBe Either.Right(body)
    }

    test("an update in the new format clears the deprecated fields of the current application") {
        val current = json("""{"id": 1, $legacyBody, "additional_information": null, "application_details": $mfrrDetails}""")

        val mapped = LegacyApplicationMapping.apply(json("""{"application_details": $mfrrDetails}"""), current, listOf(mfrr)).shouldBeRight()

        mapped["maximum_active_power_up"] shouldBe JsonNull
        mapped["ramping_description"] shouldBe JsonNull
        mapped.containsKey("additional_information") shouldBe false
    }

    test("a request cannot use both formats") {
        val both = json("""{"maximum_active_power_up": 150.5, "application_details": $mfrrDetails}""")

        LegacyApplicationMapping.apply(both, null, listOf(mfrr)).shouldBeLeft().message shouldContain "cannot be used together with application_details"
    }

    test("an update of one deprecated field is completed with the current fields, or the current details") {
        val withColumns = json("""{"id": 1, $legacyBody, "additional_information": null, "application_details": $mfrrDetails}""")
        val detailsOnly = json("""{"id": 1, "maximum_active_power_up": null, "application_details": $mfrrDetails}""")

        for (current in listOf(withColumns, detailsOnly)) {
            val mapped = LegacyApplicationMapping.apply(json("""{"maximum_active_power_up": 200}"""), current, listOf(mfrr)).shouldBeRight()

            val section = ((mapped.details()["manual_frequency_restoration"] as JsonObject)["manual_frequency_restoration"] as JsonObject)
            section["maximum_active_power_up"].toString() shouldBe "200"
            section["ramping_capability"].toString() shouldBe "\"partial\""
            mapped["ramping_description"].toString() shouldBe "\"One by one\""
        }
    }

    test("an update that cannot make complete details is rejected when the application has details") {
        val current = json("""{"id": 1, $legacyBody, "application_details": $mfrrDetails}""")

        LegacyApplicationMapping.apply(json("""{"ramping_description": null}"""), current, listOf(mfrr)).shouldBeLeft()
    }

    test("an FCR application cannot use the deprecated fields, and clears those of an application that moved to FCR") {
        LegacyApplicationMapping.apply(json("""{"maximum_active_power_up": 1}"""), null, listOf(fcrNormal)).shouldBeLeft()
        LegacyApplicationMapping.apply(json("""{"maximum_active_power_up": null}"""), null, listOf(fcrNormal)).shouldBeRight()

        val current = json("""{"id": 1, $legacyBody, "additional_information": null, "application_details": $mfrrDetails}""")
        val mapped = LegacyApplicationMapping.apply(json("""{"application_details": {}}"""), current, listOf(fcrNormal)).shouldBeRight()

        mapped["maximum_active_power_up"] shouldBe JsonNull
        mapped["ramping_description"] shouldBe JsonNull
        mapped.containsKey("additional_information") shouldBe false
    }

    test("other applications cannot use the deprecated fields") {
        val body = json("""{$legacyBody}""")

        LegacyApplicationMapping.apply(body, null, listOf(congestion)).shouldBeLeft().message shouldContain "can only be used for mFRR"
        LegacyApplicationMapping.apply(body, null, listOf(mfrr, congestion)).shouldBeLeft().message shouldContain "can only be used for mFRR"
    }

    test("other applications without deprecated fields are left as they are") {
        val body = json("""{"id": 1}""")

        LegacyApplicationMapping.apply(body, null, listOf(congestion)) shouldBe Either.Right(body)
    }
})
