package no.elhub.flex.api.serviceprovidinggroupproductapplication

import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldBeEmpty
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.datetime.LocalDate
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsFcr
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsFcrD
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsFcrN
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsMfrr
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsMfrrRampingCapability
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetailsFcr
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetailsFcrD
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetailsFcrN
import java.math.BigDecimal

private val FCR_N = setOf(FCR_N_BUSINESS_ID)
private val FCR_D = setOf(FCR_D_BUSINESS_ID)
private val FCR_N_AND_D = setOf(FCR_N_BUSINESS_ID, FCR_D_BUSINESS_ID)
private val MFRR = setOf(MFRR_BUSINESS_ID)

private fun mfrr(
    up: String = "150.5",
    down: String = "150.5",
    rampingDescription: String = "Ramps in 5 minutes",
    additionalInformation: String? = null,
) = SpgpaApplicationDetailsMfrr(
    maximumActivePowerUp = BigDecimal(up),
    maximumActivePowerDown = BigDecimal(down),
    rampingCapability = SpgpaApplicationDetailsMfrrRampingCapability.PARTIAL,
    rampingDescription = rampingDescription,
    additionalInformation = additionalInformation,
)

private fun fcrN(up: String = "1000", down: String = "1000") = SpgpaApplicationDetailsFcrN(BigDecimal(up), BigDecimal(down))

private fun fcrD(up: String? = "800", down: String? = "600") = SpgpaApplicationDetailsFcrD(up?.let(::BigDecimal), down?.let(::BigDecimal))

private fun fcr(n: SpgpaApplicationDetailsFcrN? = null, d: SpgpaApplicationDetailsFcrD? = null) = SpgpaApplicationDetailsFcr(
    serviceProviderContactInformation = "Kari Nordmann, +47 000 00 000",
    technicalContactInformation = "Ola Nordmann, +47 000 00 000",
    limitedEnergyReservoir = false,
    variableProductionConsumption = true,
    plannedPrequalificationTestDate = LocalDate(2026, 12, 1),
    fcrN = n,
    fcrD = d,
)

private fun assessment(n: SpgpaAssessmentDetailsFcrN? = null, d: SpgpaAssessmentDetailsFcrD? = null) = SpgpaAssessmentDetailsFcr(n, d)

private fun approvedN(up: String = "900", down: String = "900") = SpgpaAssessmentDetailsFcrN(BigDecimal(up), BigDecimal(down))

private fun approvedD(up: String? = "700", down: String? = "500") = SpgpaAssessmentDetailsFcrD(up?.let(::BigDecimal), down?.let(::BigDecimal))

private fun resolve(
    current: CurrentDetails,
    productTypes: Set<String>,
    application: Field<SpgpaApplicationDetails?> = Field.Absent,
    productTypesChanged: Boolean = false,
    assessment: Field<SpgpaAssessmentDetails?> = Field.Absent,
) = resolveDetails(current, productTypes, productTypesChanged, application, assessment)

@Suppress("MagicNumber")
class SpgpaDetailsTest :
    FunSpec({
        // SPGPA-VAL013
        context("validating details") {
            test("valid details of each variant have no problems") {
                validateDetails(MFRR, mfrr(), null).shouldBeEmpty()
                validateDetails(FCR_N, fcr(n = fcrN()), null).shouldBeEmpty()
                validateDetails(FCR_D, fcr(d = fcrD()), null).shouldBeEmpty()
                validateDetails(FCR_N_AND_D, fcr(n = fcrN(), d = fcrD()), assessment(approvedN(), approvedD())).shouldBeEmpty()
            }

            test("product types without a variant have no details") {
                validateDetails(setOf("manual_congestion"), null, null).shouldBeEmpty()
                validateDetails(setOf("manual_congestion"), mfrr(), null) shouldContain "application_details is not allowed for these product types"
                validateDetails(setOf("manual_congestion"), null, assessment()) shouldContain "assessment_details is not allowed for these product types"
            }

            test("the details are required for a variant, with the kind of the variant") {
                validateDetails(FCR_N, null, null) shouldContainExactly listOf("application_details is required for product type $FCR_N_BUSINESS_ID")
                validateDetails(FCR_N, mfrr(), null) shouldContainExactly listOf("application_details.kind must be $FCR_N_BUSINESS_ID")
                validateDetails(MFRR, fcr(n = fcrN()), null) shouldContainExactly listOf("application_details.kind must be $MFRR_BUSINESS_ID")
            }

            test("a section is present if and only if its product type is applied for") {
                validateDetails(FCR_N, fcr(), null) shouldContainExactly listOf("application_details.fcr_n is required for product type $FCR_N_BUSINESS_ID")
                validateDetails(FCR_N, fcr(n = fcrN(), d = fcrD()), null) shouldContainExactly
                    listOf("application_details.fcr_d is not allowed without product type $FCR_D_BUSINESS_ID")
                validateDetails(FCR_D, fcr(n = fcrN(), d = fcrD()), null) shouldContainExactly
                    listOf("application_details.fcr_n is not allowed without product type $FCR_N_BUSINESS_ID")
                validateDetails(FCR_N_AND_D, fcr(n = fcrN()), null) shouldContainExactly
                    listOf("application_details.fcr_d is required for product type $FCR_D_BUSINESS_ID")
            }

            test("the directions of FCR-N are equal") {
                validateDetails(FCR_N, fcr(n = fcrN(up = "1000", down = "900")), null) shouldContainExactly
                    listOf("application_details.fcr_n.maximum_active_power_up and application_details.fcr_n.maximum_active_power_down must be equal")
                validateDetails(FCR_N, fcr(n = fcrN(up = "1000.0", down = "1000.000")), null).shouldBeEmpty()
            }

            test("FCR-D has at least one direction") {
                validateDetails(FCR_D, fcr(d = fcrD(up = null, down = null)), null) shouldContainExactly
                    listOf("application_details.fcr_d must contain maximum_active_power_up or maximum_active_power_down")
                validateDetails(FCR_D, fcr(d = fcrD(up = "800", down = null)), null).shouldBeEmpty()
                validateDetails(FCR_D, fcr(d = fcrD(up = null, down = "600")), null).shouldBeEmpty()
            }

            test("the contact information is not empty") {
                validateDetails(FCR_N, fcr(n = fcrN()).copy(serviceProviderContactInformation = " "), null) shouldContainExactly
                    listOf("application_details.service_provider_contact_information must not be empty")
                validateDetails(FCR_N, fcr(n = fcrN()).copy(technicalContactInformation = ""), null) shouldContainExactly
                    listOf("application_details.technical_contact_information must not be empty")
            }

            test("the powers are within the limits of the schema") {
                validateDetails(MFRR, mfrr(up = "-1"), null) shouldContainExactly listOf("application_details.maximum_active_power_up must be at least 0")
                validateDetails(MFRR, mfrr(down = "1000000"), null) shouldContainExactly
                    listOf("application_details.maximum_active_power_down must be at most 999999.999")
                validateDetails(MFRR, mfrr(up = "1.0001"), null) shouldContainExactly
                    listOf("application_details.maximum_active_power_up must be a multiple of 0.001")
                validateDetails(MFRR, mfrr(up = "999999.999", down = "0"), null).shouldBeEmpty()
                validateDetails(FCR_D, fcr(d = fcrD(up = "-0.5", down = null)), null) shouldContainExactly
                    listOf("application_details.fcr_d.maximum_active_power_up must be at least 0")
            }

            test("the text of mFRR is within the limits of the schema") {
                validateDetails(MFRR, mfrr(rampingDescription = ""), null) shouldContainExactly listOf("application_details.ramping_description must not be empty")
                validateDetails(MFRR, mfrr(additionalInformation = "x".repeat(512)), null).shouldBeEmpty()
                validateDetails(MFRR, mfrr(additionalInformation = "x".repeat(513)), null) shouldContainExactly
                    listOf("application_details.additional_information must be at most 512 characters")
            }

            test("all the problems are reported at once") {
                validateDetails(FCR_N_AND_D, fcr(n = fcrN(up = "1", down = "2"), d = fcrD(up = null, down = null)), null) shouldContainExactlyInAnyOrder listOf(
                    "application_details.fcr_n.maximum_active_power_up and application_details.fcr_n.maximum_active_power_down must be equal",
                    "application_details.fcr_d must contain maximum_active_power_up or maximum_active_power_down",
                )
            }

            context("the assessment") {
                test("is only allowed for variants that have one") {
                    validateDetails(MFRR, mfrr(), assessment()) shouldContainExactly
                        listOf("assessment_details is not allowed for product type $MFRR_BUSINESS_ID")
                }

                test("has the same sections as the application") {
                    validateDetails(FCR_N, fcr(n = fcrN()), assessment()) shouldContainExactly
                        listOf("assessment_details.fcr_n is required for product type $FCR_N_BUSINESS_ID")
                    validateDetails(FCR_N, fcr(n = fcrN()), assessment(approvedN(), approvedD())) shouldContainExactly
                        listOf("assessment_details.fcr_d is not allowed without product type $FCR_D_BUSINESS_ID")
                    validateDetails(FCR_N_AND_D, fcr(n = fcrN(), d = fcrD()), assessment(approvedN(), approvedD())).shouldBeEmpty()
                }

                test("approves the same value in both directions for FCR-N, and at least one for FCR-D") {
                    validateDetails(FCR_N_AND_D, fcr(n = fcrN(), d = fcrD()), assessment(approvedN(up = "900", down = "800"), approvedD(up = null, down = null))) shouldContainExactlyInAnyOrder
                        listOf(
                            "assessment_details.fcr_n.approved_maximum_active_power_up and assessment_details.fcr_n.approved_maximum_active_power_down must be equal",
                            "assessment_details.fcr_d must contain approved_maximum_active_power_up or approved_maximum_active_power_down",
                        )
                }
            }
        }

        context("resolving the details of a change") {
            test("nothing is done when the request does not touch the details or the product types") {
                resolve(CurrentDetails(), setOf("manual_congestion")).shouldBeRight() shouldBe DetailsWrite(Field.Absent, Field.Absent)
                resolve(CurrentDetails(fcr(n = fcrN()), null, ProductVariant.FCR), FCR_D).shouldBeRight() shouldBe DetailsWrite(Field.Absent, Field.Absent)
            }

            test("takes the application details as they are") {
                val details = fcr(n = fcrN(), d = fcrD())

                val write = resolve(CurrentDetails(), FCR_N_AND_D, Field.Value(details), productTypesChanged = true).shouldBeRight()

                write shouldBe DetailsWrite(Field.Value(details), Field.Absent)
            }

            test("requires the application details when the product types are new") {
                resolve(CurrentDetails(), FCR_N, productTypesChanged = true).shouldBeLeft() shouldContainExactly
                    listOf("application_details is required for product type $FCR_N_BUSINESS_ID")
            }

            test("keeps the current details when the variant stays the same, but checks the sections when the product types change") {
                val current = CurrentDetails(fcr(n = fcrN()), null, ProductVariant.FCR)

                resolve(current, FCR_N, productTypesChanged = true).shouldBeRight() shouldBe DetailsWrite(Field.Absent, Field.Absent)
                resolve(current, FCR_N_AND_D, productTypesChanged = true).shouldBeLeft() shouldContainExactly
                    listOf("application_details.fcr_d is required for product type $FCR_D_BUSINESS_ID")
            }

            test("removes the details of the previous variant, and requires those of the new one") {
                val current = CurrentDetails(mfrr(), null, ProductVariant.MFRR)

                resolve(current, setOf("manual_congestion"), productTypesChanged = true).shouldBeRight() shouldBe DetailsWrite(Field.Value(null), Field.Absent)
                resolve(current, FCR_N, productTypesChanged = true).shouldBeLeft() shouldContainExactly
                    listOf("application_details is required for product type $FCR_N_BUSINESS_ID")
            }

            test("an assessment that no longer matches the product types makes the change invalid") {
                val current = CurrentDetails(fcr(n = fcrN(), d = fcrD()), assessment(approvedN(), approvedD()), ProductVariant.FCR)

                resolve(current, FCR_N, productTypesChanged = true).shouldBeLeft() shouldContain
                    "assessment_details.fcr_d is not allowed without product type $FCR_D_BUSINESS_ID"
            }

            test("takes the assessment as it is, and checks it") {
                val current = CurrentDetails(fcr(n = fcrN()), null, ProductVariant.FCR)

                resolve(current, FCR_N, assessment = Field.Value(assessment(n = approvedN()))).shouldBeRight()
                    .assessment.shouldBeInstanceOf<Field.Value<*>>()
                resolve(current, FCR_N, assessment = Field.Value(assessment())).shouldBeLeft()
            }
        }
    })
