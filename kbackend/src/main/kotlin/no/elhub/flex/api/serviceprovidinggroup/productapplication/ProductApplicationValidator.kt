package no.elhub.flex.api.serviceprovidinggroup.productapplication

import no.elhub.flex.api.model.dto.generated.models.SpgpaActivePower
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetails
import no.elhub.flex.api.serviceprovidinggroup.productapplication.ApplicationProductType.FCR_DISTURBANCE
import no.elhub.flex.api.serviceprovidinggroup.productapplication.ApplicationProductType.FCR_NORMAL

/** A broken validation rule, with the id of the rule as in the documentation of the resource. */
data class Violation(val rule: String, val message: String)

const val VAL012 = "SPGPA-VAL012"
const val VAL013 = "SPGPA-VAL013"
const val VAL014 = "SPGPA-VAL014"

private const val APPLICATION_DETAILS = "application_details"
private const val ASSESSMENT_DETAILS = "assessment_details"
private const val MAX_POWER_SCALE = 3

/**
 * Validates the product types of a product application, and its application and assessment details.
 * The rules depend on [ProductApplicationRegistry].
 */
object ProductApplicationValidator {
    /** SPGPA-VAL012: the product types can be applied for, and are a single product type or an allowed combination. */
    fun validateCombination(types: List<ProductTypeRef>): List<Violation> {
        val businessIds = types.map { it.businessId }
        return buildList {
            if (businessIds.size != businessIds.toSet().size) {
                add(Violation(VAL012, "product_type_ids must not contain duplicates"))
            }
            val unsupported = businessIds.filter { ApplicationProductType.of(it) == null }
            if (unsupported.isNotEmpty()) {
                add(Violation(VAL012, "product_type_ids contains product types that cannot be applied for: ${unsupported.joinToString()}"))
            }
            if (!ProductApplicationRegistry.isAllowedCombination(businessIds.toSet())) {
                add(Violation(VAL012, "product_type_ids is not an allowed combination of product types"))
            }
        }
    }

    /** SPGPA-VAL013: the application details match the product types and are valid. */
    fun validateApplicationDetails(types: List<ProductTypeRef>, details: SpgpaApplicationDetails?): List<Violation> {
        val fcr = details?.automaticFrequencyContainment
        val mfrr = details?.manualFrequencyRestoration?.manualFrequencyRestoration
        val present = setOfNotNull(
            FCR_NORMAL.businessId.takeIf { fcr?.automaticFrequencyContainmentNormal != null },
            FCR_DISTURBANCE.businessId.takeIf { fcr?.automaticFrequencyContainmentDisturbance != null },
            ApplicationProductType.MFRR.businessId.takeIf { mfrr != null },
        )
        val emptyGroups = listOfNotNull(
            ProductGroup.FCR.id.takeIf { fcr != null && fcr.automaticFrequencyContainmentNormal == null && fcr.automaticFrequencyContainmentDisturbance == null },
            ProductGroup.MFRR.id.takeIf { details?.manualFrequencyRestoration != null && mfrr == null },
        )
        val values = power(fcr?.automaticFrequencyContainmentNormal, equal = true) +
            power(fcr?.automaticFrequencyContainmentDisturbance) +
            power(mfrr?.let { SpgpaActivePower(it.maximumActivePowerUp, it.maximumActivePowerDown) })
        return (compareSections(APPLICATION_DETAILS, expectedSections(types), present) + emptyGroups(APPLICATION_DETAILS, emptyGroups) + values)
            .map { Violation(VAL013, it) }
    }

    /** SPGPA-VAL013: the assessment details match the product types and are valid. */
    fun validateAssessmentDetails(types: List<ProductTypeRef>, details: SpgpaAssessmentDetails?): List<Violation> {
        if (details == null) return emptyList()
        val fcr = details.automaticFrequencyContainment
        val present = setOfNotNull(
            FCR_NORMAL.businessId.takeIf { fcr?.automaticFrequencyContainmentNormal != null },
            FCR_DISTURBANCE.businessId.takeIf { fcr?.automaticFrequencyContainmentDisturbance != null },
        )
        val emptyGroups = listOfNotNull(
            ProductGroup.FCR.id.takeIf { fcr != null && fcr.automaticFrequencyContainmentNormal == null && fcr.automaticFrequencyContainmentDisturbance == null },
        )
        val values = power(fcr?.automaticFrequencyContainmentNormal, equal = true) +
            power(fcr?.automaticFrequencyContainmentDisturbance)
        return (compareSections(ASSESSMENT_DETAILS, expectedSections(types) { it.hasAssessment }, present) + emptyGroups(ASSESSMENT_DETAILS, emptyGroups) + values)
            .map { Violation(VAL013, it) }
    }

    /** SPGPA-VAL014: the assessment details are given for the product types that have them, to be prequalified. */
    fun validateAssessmentRequired(types: List<ProductTypeRef>, details: SpgpaAssessmentDetails?): List<Violation> {
        val expected = expectedSections(types) { it.hasAssessment }
        if (expected.isEmpty() || details != null) return emptyList()
        return listOf(Violation(VAL014, "$ASSESSMENT_DETAILS is required for product type ${expected.joinToString()} to be prequalified"))
    }

    /**
     * The power of a section. FCR-N has the same power in both directions, and the power has at most three decimals.
     * The other rules of the values are validation annotations of the generated models, which cannot compare two
     * fields or express `multipleOf`.
     */
    private fun power(power: SpgpaActivePower?, equal: Boolean = false): List<String> {
        if (power == null) return emptyList()
        return buildList {
            if (listOf(power.maximumActivePowerUp, power.maximumActivePowerDown).any { it.stripTrailingZeros().scale() > MAX_POWER_SCALE }) {
                add("maximum active power must have at most $MAX_POWER_SCALE decimals")
            }
            if (equal && power.maximumActivePowerUp.compareTo(power.maximumActivePowerDown) != 0) {
                add("maximum active power up and down must be equal for ${FCR_NORMAL.businessId}")
            }
        }
    }

    private fun expectedSections(types: List<ProductTypeRef>, hasSection: (ApplicationProductType) -> Boolean = { true }): Set<String> =
        types.mapNotNull { ApplicationProductType.of(it.businessId) }.filter(hasSection).map { it.businessId }.toSet()

    private fun emptyGroups(root: String, groups: List<String>): List<String> = groups.map { "$root.$it must have at least one section" }

    /** A section is present if, and only if, the product type that has it is applied for. */
    private fun compareSections(root: String, expected: Set<String>, present: Set<String>): List<String> =
        (expected - present).map { "$root is required for product type $it" } +
            (present - expected).map { "$root is not allowed without product type $it" }
}
