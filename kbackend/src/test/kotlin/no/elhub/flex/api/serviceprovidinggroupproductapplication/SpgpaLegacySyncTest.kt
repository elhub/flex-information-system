package no.elhub.flex.api.serviceprovidinggroupproductapplication

import io.kotest.assertions.arrow.core.shouldBeLeft
import io.kotest.assertions.arrow.core.shouldBeRight
import io.kotest.core.spec.style.FunSpec
import io.kotest.matchers.collections.shouldContain
import io.kotest.matchers.collections.shouldContainExactly
import io.kotest.matchers.collections.shouldContainExactlyInAnyOrder
import io.kotest.matchers.shouldBe
import io.kotest.matchers.types.shouldBeInstanceOf
import kotlinx.datetime.LocalDate
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsFcr
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsFcrN
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsMfrr
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsMfrrRampingCapability
import java.math.BigDecimal

private val LEGACY = LegacyFields(
    maximumActivePowerUp = BigDecimal("150.5"),
    maximumActivePowerDown = BigDecimal("100"),
    rampingCapability = "always",
    rampingDescription = "Ramps in 5 minutes",
    additionalInformation = "Weekdays only",
)

private fun mfrr(up: String = "150", down: String = "100", additionalInformation: String? = null) = SpgpaApplicationDetailsMfrr(
    maximumActivePowerUp = BigDecimal(up),
    maximumActivePowerDown = BigDecimal(down),
    rampingCapability = SpgpaApplicationDetailsMfrrRampingCapability.PARTIAL,
    rampingDescription = "Ramps in 5 minutes",
    additionalInformation = additionalInformation,
)

private fun fcr() = SpgpaApplicationDetailsFcr(
    serviceProviderContactInformation = "Kari",
    technicalContactInformation = "Ola",
    limitedEnergyReservoir = false,
    variableProductionConsumption = true,
    plannedPrequalificationTestDate = LocalDate(2026, 12, 1),
    fcrN = SpgpaApplicationDetailsFcrN(BigDecimal.ONE, BigDecimal.ONE),
)

private val ALL = LegacyField.entries.toSet()

private fun sync(
    variant: ProductVariant?,
    legacy: LegacyRequest,
    application: Field<SpgpaApplicationDetails?> = Field.Absent,
    current: CurrentDetails = CurrentDetails(),
    currentLegacy: LegacyFields = LegacyFields.EMPTY,
) = applicationWithLegacy(variant, current, currentLegacy, legacy, application)

@Suppress("MagicNumber")
class SpgpaLegacySyncTest :
    FunSpec({
        context("the application details given the legacy fields") {
            test("for mFRR, they are built from the legacy fields") {
                val application = sync(ProductVariant.MFRR, LegacyRequest(LEGACY, ALL)).shouldBeRight()

                val details = (application as Field.Value).value.shouldBeInstanceOf<SpgpaApplicationDetailsMfrr>()
                details.maximumActivePowerUp shouldBe BigDecimal("150.5")
                details.maximumActivePowerDown shouldBe BigDecimal("100")
                details.rampingCapability shouldBe SpgpaApplicationDetailsMfrrRampingCapability.ALWAYS
                details.rampingDescription shouldBe "Ramps in 5 minutes"
                details.additionalInformation shouldBe "Weekdays only"
            }

            test("for mFRR, the legacy fields that are not in the request are taken from the current ones") {
                val current = mfrr(up = "1", down = "2")
                val request = LegacyRequest(LegacyFields(maximumActivePowerUp = BigDecimal("5")), setOf(LegacyField.MAXIMUM_ACTIVE_POWER_UP))

                val application = sync(ProductVariant.MFRR, request, current = CurrentDetails(current, null, ProductVariant.MFRR), currentLegacy = LegacyFields.of(current))
                    .shouldBeRight()

                val details = (application as Field.Value).value.shouldBeInstanceOf<SpgpaApplicationDetailsMfrr>()
                details.maximumActivePowerUp shouldBe BigDecimal("5")
                details.maximumActivePowerDown shouldBe BigDecimal("2")
            }

            test("for mFRR, it reports what is missing") {
                val request = LegacyRequest(LegacyFields(rampingCapability = "always"), setOf(LegacyField.RAMPING_CAPABILITY))

                sync(ProductVariant.MFRR, request).shouldBeLeft() shouldContainExactlyInAnyOrder
                    listOf(
                        "maximum_active_power_up is required for product type $MFRR_BUSINESS_ID",
                        "maximum_active_power_down is required for product type $MFRR_BUSINESS_ID",
                        "ramping_description is required for product type $MFRR_BUSINESS_ID",
                    )
            }

            test("for mFRR, it rejects a ramping capability that does not exist") {
                sync(ProductVariant.MFRR, LegacyRequest(LEGACY.copy(rampingCapability = "sometimes"), ALL)).shouldBeLeft() shouldContainExactly
                    listOf("ramping_capability must be one of: always, partial, never")
            }

            test("for mFRR, the legacy fields of an application that has no details yet are used") {
                val current = CurrentDetails(null, null, ProductVariant.MFRR)

                sync(ProductVariant.MFRR, LegacyRequest.NONE, current = current, currentLegacy = LEGACY).shouldBeRight().shouldBeInstanceOf<Field.Value<*>>()
            }

            test("for mFRR, the details are left alone when the legacy fields are not in the request") {
                val current = CurrentDetails(mfrr(), null, ProductVariant.MFRR)

                sync(ProductVariant.MFRR, LegacyRequest.NONE, current = current).shouldBeRight() shouldBe Field.Absent
            }

            test("for mFRR, legacy fields that agree with the details are accepted") {
                val details = mfrr(up = "150.500")
                val request = LegacyRequest(LegacyFields.of(details).copy(maximumActivePowerUp = BigDecimal("150.5")), ALL)

                sync(ProductVariant.MFRR, request, Field.Value(details)).shouldBeRight() shouldBe Field.Value(details)
            }

            test("for mFRR, legacy fields that conflict with the details are rejected") {
                val details = mfrr()
                val request = LegacyRequest(
                    LegacyFields.of(details).copy(maximumActivePowerDown = BigDecimal("1"), rampingDescription = "Other"),
                    setOf(LegacyField.MAXIMUM_ACTIVE_POWER_DOWN, LegacyField.RAMPING_DESCRIPTION),
                )

                sync(ProductVariant.MFRR, request, Field.Value(details)).shouldBeLeft() shouldContainExactlyInAnyOrder
                    listOf(
                        "maximum_active_power_down conflicts with application_details.maximum_active_power_down",
                        "ramping_description conflicts with application_details.ramping_description",
                    )
            }

            test("for FCR, legacy fields with a value are rejected") {
                val request = LegacyRequest(LegacyFields(maximumActivePowerUp = BigDecimal.ONE), setOf(LegacyField.MAXIMUM_ACTIVE_POWER_UP))

                sync(ProductVariant.FCR, request, Field.Value(fcr())).shouldBeLeft() shouldContain
                    "maximum_active_power_up cannot be used for product types of kind $FCR_N_BUSINESS_ID, use application_details"
            }

            test("for FCR, legacy fields that are null are accepted") {
                val request = LegacyRequest(LegacyFields.EMPTY, setOf(LegacyField.MAXIMUM_ACTIVE_POWER_UP))

                sync(ProductVariant.FCR, request, Field.Value(fcr())).shouldBeRight() shouldBe Field.Value(fcr())
            }

            test("for the others, the application details are what the request says") {
                sync(null, LegacyRequest(LEGACY, ALL)).shouldBeRight() shouldBe Field.Absent
            }
        }

        context("the legacy columns given the application details") {
            test("for mFRR, they are copied from the details") {
                val details = mfrr(additionalInformation = null)

                val columns = legacyColumns(ProductVariant.MFRR, LegacyFields.EMPTY, LegacyRequest.NONE, Field.Value(details))

                columns shouldBe LegacyField.entries.associateWith { LegacyFields.of(details)[it] }
                columns[LegacyField.ADDITIONAL_INFORMATION] shouldBe null
            }

            test("for mFRR, they are left alone when the details are") {
                legacyColumns(ProductVariant.MFRR, LEGACY, LegacyRequest.NONE, Field.Absent) shouldBe emptyMap()
            }

            test("for FCR, the ones that are set are cleared") {
                val columns = legacyColumns(ProductVariant.FCR, LEGACY, LegacyRequest.NONE, Field.Value(fcr()))

                columns.keys shouldContainExactlyInAnyOrder LegacyField.entries
                columns.values.all { it == null } shouldBe true
                legacyColumns(ProductVariant.FCR, LegacyFields.EMPTY, LegacyRequest.NONE, Field.Value(fcr())) shouldBe emptyMap()
            }

            test("for the others, they are what the request says") {
                val request = LegacyRequest(
                    LegacyFields(maximumActivePowerUp = BigDecimal("3")),
                    setOf(LegacyField.MAXIMUM_ACTIVE_POWER_UP, LegacyField.ADDITIONAL_INFORMATION),
                )

                legacyColumns(null, LegacyFields.EMPTY, request, Field.Absent) shouldBe
                    mapOf(LegacyField.MAXIMUM_ACTIVE_POWER_UP to BigDecimal("3"), LegacyField.ADDITIONAL_INFORMATION to null)
            }
        }
    })
