package no.elhub.flex.api.serviceprovidinggroup.productapplication

import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldHaveSize
import io.kotest.matchers.shouldBe
import io.kotest.matchers.string.shouldContain
import kotlinx.datetime.LocalDate
import no.elhub.flex.api.model.dto.generated.models.ContactInformation
import no.elhub.flex.api.model.dto.generated.models.SpgpaActivePower
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsFcr
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsMfrr
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetailsFcr
import no.elhub.flex.api.model.dto.generated.models.TechnicalContactInformation
import java.math.BigDecimal
import io.kotest.matchers.collections.shouldContain as shouldContainElement

private val fcrNormal = ProductTypeRef(1, "automatic_frequency_containment_normal", "automatic_frequency_containment")
private val fcrDisturbance = ProductTypeRef(2, "automatic_frequency_containment_disturbance", "automatic_frequency_containment")
private val mfrr = ProductTypeRef(3, "manual_frequency_restoration", "manual_frequency_restoration")
private val congestion = ProductTypeRef(4, "manual_congestion", "manual_congestion")
private val voltage = ProductTypeRef(5, "manual_voltage", "manual_voltage")

private fun power(up: Int, down: Int) = SpgpaActivePower(BigDecimal(up), BigDecimal(down))

private fun fcr(
    normal: SpgpaActivePower? = power(12, 12),
    disturbance: SpgpaActivePower? = null,
) = SpgpaApplicationDetails(
    automaticFrequencyContainment = SpgpaApplicationDetailsFcr(
        serviceProviderContactInformation = ContactInformation(name = "Kari", email = "kari@example.org"),
        technicalContactInformation = TechnicalContactInformation(name = "Ola", organisation = "Example AS", email = "ola@example.org"),
        limitedEnergyReservoir = false,
        variableProductionConsumption = true,
        plannedPrequalificationTestDate = LocalDate(2026, 12, 1),
        automaticFrequencyContainmentNormal = normal,
        automaticFrequencyContainmentDisturbance = disturbance,
    ),
)

class ProductApplicationValidatorTest : FunSpec({
    context("the combination of product types") {
        test("can be a single product type, FCR-N with FCR-D, or a subset of it") {
            listOf(listOf(mfrr), listOf(fcrNormal), listOf(fcrDisturbance), listOf(fcrNormal, fcrDisturbance))
                .forEach { ProductApplicationValidator.validateCombination(it).shouldBeEmpty() }
        }

        test("cannot be any other set of several product types") {
            listOf(listOf(fcrNormal, mfrr), listOf(fcrDisturbance, mfrr)).forEach {
                ProductApplicationValidator.validateCombination(it).map { v -> v.rule } shouldBe listOf(VAL012)
            }
        }

        test("cannot have a product type without application details") {
            ProductApplicationValidator.validateCombination(listOf(congestion)).map { it.message } shouldBe
                listOf("product_type_ids contains product types that cannot be applied for: manual_congestion")
            ProductApplicationValidator.validateCombination(listOf(fcrNormal, voltage)).map { it.rule } shouldBe listOf(VAL012, VAL012)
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

        test("are required for the product types applied for") {
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal), null) shouldHaveSize 1
            ProductApplicationValidator.validateApplicationDetails(listOf(mfrr), fcr()).map { it.message } shouldContainElement
                "application_details is not allowed without product type automatic_frequency_containment_normal"
        }

        test("need a section for the product types applied for, and no others") {
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal, fcrDisturbance), fcr()).map { it.message } shouldBe
                listOf("application_details is required for product type automatic_frequency_containment_disturbance")
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal), fcr(disturbance = power(1, 1))).map { it.message } shouldBe
                listOf("application_details is not allowed without product type automatic_frequency_containment_disturbance")
        }

        test("cannot have a group without a section") {
            ProductApplicationValidator.validateApplicationDetails(listOf(mfrr), fcr(normal = null)).map { it.message } shouldContainElement
                "application_details.automatic_frequency_containment must have at least one section"
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal), SpgpaApplicationDetails(manualFrequencyRestoration = SpgpaApplicationDetailsMfrr())).map { it.message } shouldContainElement
                "application_details.manual_frequency_restoration must have at least one section"
        }

        test("have at most three decimals of power") {
            ProductApplicationValidator.validateApplicationDetails(listOf(fcrNormal), fcr(normal = SpgpaActivePower(BigDecimal("1.0001"), BigDecimal("1.0001")))).map { it.message }.forEach { it shouldContain "at most 3 decimals" }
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
            ProductApplicationValidator.validateAssessmentRequired(listOf(fcrNormal, fcrDisturbance), null).single().message shouldContain
                "is required for product type automatic_frequency_containment_normal, automatic_frequency_containment_disturbance"
            ProductApplicationValidator.validateAssessmentRequired(listOf(fcrNormal), assessmentOf(power(9, 9), null)).shouldBeEmpty()
            ProductApplicationValidator.validateAssessmentRequired(listOf(mfrr), null).shouldBeEmpty()
        }
    }
})

private fun assessmentOf(normal: SpgpaActivePower?, disturbance: SpgpaActivePower?) = SpgpaAssessmentDetails(
    automaticFrequencyContainment = SpgpaAssessmentDetailsFcr(normal, disturbance),
)
