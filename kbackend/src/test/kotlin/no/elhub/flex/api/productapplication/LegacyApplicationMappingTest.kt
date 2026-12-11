package no.elhub.flex.api.productapplication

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
    test("an mFRR application sent with the deprecated fields gets application details") {
        val body = json("""{$legacyBody, "additional_information": "Text"}""")

        val mapped = LegacyApplicationMapping.apply(body, null, listOf(mfrr)).shouldBeRight()

        mapped.details() shouldBe json(
            """{"additional_information": "Text", "manual_frequency_restoration": {"manual_frequency_restoration": {
                "maximum_active_power_up": 150.5, "maximum_active_power_down": 100,
                "ramping_capability": "partial", "ramping_description": "One by one"}}}""",
        )
    }

    test("an mFRR application sent with application details gets the deprecated fields") {
        val body = json("""{"application_details": $mfrrDetails}""")

        val mapped = LegacyApplicationMapping.apply(body, null, listOf(mfrr)).shouldBeRight()

        mapped["maximum_active_power_up"].toString() shouldBe "150.5"
        mapped["ramping_description"].toString() shouldBe "\"One by one\""
        mapped["additional_information"] shouldBe JsonNull
    }

    test("an update of one deprecated field keeps the others of the current application") {
        val current = json("""{"id": 1, $legacyBody, "additional_information": null, "application_details": $mfrrDetails}""")

        val mapped = LegacyApplicationMapping.apply(json("""{"maximum_active_power_up": 200}"""), current, listOf(mfrr)).shouldBeRight()

        val section = ((mapped.details()["manual_frequency_restoration"] as JsonObject)["manual_frequency_restoration"] as JsonObject)
        section["maximum_active_power_up"].toString() shouldBe "200"
        section["ramping_capability"].toString() shouldBe "\"partial\""
    }

    test("the same values in both formats are accepted, and different values are not") {
        val same = json("""{$legacyBody, "application_details": $mfrrDetails}""")
        val different = json("""{"maximum_active_power_up": 1, "application_details": $mfrrDetails}""")

        LegacyApplicationMapping.apply(same, null, listOf(mfrr)).shouldBeRight()
        LegacyApplicationMapping.apply(different, null, listOf(mfrr)).shouldBeLeft().message shouldContain "differ from application_details"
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

    test("other applications are left as they are") {
        val body = json("""{$legacyBody}""")

        LegacyApplicationMapping.apply(body, null, listOf(congestion)) shouldBe Either.Right(body)
    }
})
