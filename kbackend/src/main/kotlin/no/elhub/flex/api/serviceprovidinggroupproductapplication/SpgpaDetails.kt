package no.elhub.flex.api.serviceprovidinggroupproductapplication

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsFcr
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsMfrr
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaAssessmentDetailsFcr
import java.math.BigDecimal

private val MAXIMUM_POWER = BigDecimal("999999.999")
private const val MAXIMUM_POWER_DECIMALS = 3
private const val MAXIMUM_ADDITIONAL_INFORMATION_LENGTH = 512

/** A field of a request: either it is not in the request, or it is, possibly with the value null. */
sealed interface Field<out T> {
    data object Absent : Field<Nothing>

    data class Value<T>(val value: T) : Field<T>
}

/** What the details of an application look like before a change, or nothing in particular when it is created. */
data class CurrentDetails(
    val application: SpgpaApplicationDetails? = null,
    val assessment: SpgpaAssessmentDetails? = null,
    val variant: ProductVariant? = null,
)

/** The details to write: a field that is absent is left as it is. */
data class DetailsWrite(
    val application: Field<SpgpaApplicationDetails?>,
    val assessment: Field<SpgpaAssessmentDetails?>,
)

private fun <T> Field<T>.orElse(current: T): T = if (this is Field.Value) value else current

/**
 * Works out what to write for the details of an application with the [productTypes] (their business IDs), given the
 * [current] details and what the request asks for in [application] and [assessment]. The request is rejected with the
 * list of problems if the details that result are not valid for the product types.
 *
 * Nothing is checked if the request touches neither the details nor the product types. The application details of an
 * application are kept when the variant stays the same, and are removed when it changes: the request must then give
 * the details of the new variant.
 */
fun resolveDetails(
    current: CurrentDetails,
    productTypes: Set<String>,
    productTypesChanged: Boolean,
    application: Field<SpgpaApplicationDetails?>,
    assessment: Field<SpgpaAssessmentDetails?>,
): Either<List<String>, DetailsWrite> {
    if (!productTypesChanged && application is Field.Absent && assessment is Field.Absent) {
        return DetailsWrite(Field.Absent, Field.Absent).right()
    }

    val variant = ProductVariant.of(productTypes)
    val keepsApplication = variant == current.variant && (variant == null || current.application != null)
    val applicationToWrite = when {
        application is Field.Value -> application
        keepsApplication -> Field.Absent
        else -> Field.Value(null)
    }

    val problems = validateDetails(productTypes, applicationToWrite.orElse(current.application), assessment.orElse(current.assessment))
    return if (problems.isEmpty()) DetailsWrite(applicationToWrite, assessment).right() else problems.left()
}

/**
 * SPGPA-VAL013: whether the [application] and [assessment] details are valid for the [productTypes] (business IDs).
 *
 * - The details exist if and only if the product types have a variant, and have the `kind` of the variant.
 * - A section of FCR is present if and only if its product type is applied for.
 * - The assessment details only exist for variants that have an assessment.
 * - The values are valid for the schema: ranges, lengths, and what the schema cannot say, such as that the directions
 *   of FCR-N are equal and that FCR-D has at least one direction.
 */
fun validateDetails(
    productTypes: Set<String>,
    application: SpgpaApplicationDetails?,
    assessment: SpgpaAssessmentDetails?,
): List<String> {
    val errors = mutableListOf<String>()
    val variant = ProductVariant.of(productTypes)
    if (variant == null) {
        if (application != null) errors += "application_details is not allowed for these product types"
        if (assessment != null) errors += "assessment_details is not allowed for these product types"
        return errors
    }

    when (application) {
        null -> errors += "application_details is required for product type ${productTypes.sorted().joinToString(", ")}"

        is SpgpaApplicationDetailsMfrr ->
            if (variant == ProductVariant.MFRR) validateMfrr(application, errors) else errors += kindMismatch(variant)

        is SpgpaApplicationDetailsFcr ->
            if (variant == ProductVariant.FCR) validateFcr(application, productTypes, errors) else errors += kindMismatch(variant)
    }

    when {
        assessment == null -> Unit
        !variant.hasAssessment -> errors += "assessment_details is not allowed for product type ${productTypes.sorted().joinToString(", ")}"
        assessment is SpgpaAssessmentDetailsFcr && variant == ProductVariant.FCR -> validateFcrAssessment(assessment, productTypes, errors)
        else -> errors += "assessment_details.kind must be ${variant.kind}"
    }
    return errors
}

private fun kindMismatch(variant: ProductVariant) = "application_details.kind must be ${variant.kind}"

private fun validateMfrr(details: SpgpaApplicationDetailsMfrr, errors: MutableList<String>) {
    errors.checkPower("application_details.maximum_active_power_up", details.maximumActivePowerUp)
    errors.checkPower("application_details.maximum_active_power_down", details.maximumActivePowerDown)
    if (details.rampingDescription.isEmpty()) errors += "application_details.ramping_description must not be empty"
    if ((details.additionalInformation?.length ?: 0) > MAXIMUM_ADDITIONAL_INFORMATION_LENGTH) {
        errors += "application_details.additional_information must be at most $MAXIMUM_ADDITIONAL_INFORMATION_LENGTH characters"
    }
}

private fun validateFcr(details: SpgpaApplicationDetailsFcr, productTypes: Set<String>, errors: MutableList<String>) {
    if (details.serviceProviderContactInformation.isBlank()) errors += "application_details.service_provider_contact_information must not be empty"
    if (details.technicalContactInformation.isBlank()) errors += "application_details.technical_contact_information must not be empty"
    checkSections("application_details", productTypes, details.fcrN != null, details.fcrD != null, errors)
    details.fcrN?.let { errors.checkFcrN("application_details.fcr_n", "maximum_active_power", it.maximumActivePowerUp, it.maximumActivePowerDown) }
    details.fcrD?.let { errors.checkFcrD("application_details.fcr_d", "maximum_active_power", it.maximumActivePowerUp, it.maximumActivePowerDown) }
}

private fun validateFcrAssessment(details: SpgpaAssessmentDetailsFcr, productTypes: Set<String>, errors: MutableList<String>) {
    checkSections("assessment_details", productTypes, details.fcrN != null, details.fcrD != null, errors)
    details.fcrN?.let {
        errors.checkFcrN("assessment_details.fcr_n", "approved_maximum_active_power", it.approvedMaximumActivePowerUp, it.approvedMaximumActivePowerDown)
    }
    details.fcrD?.let {
        errors.checkFcrD("assessment_details.fcr_d", "approved_maximum_active_power", it.approvedMaximumActivePowerUp, it.approvedMaximumActivePowerDown)
    }
}

/** A section is present if and only if its product type is applied for. */
private fun checkSections(parent: String, productTypes: Set<String>, hasFcrN: Boolean, hasFcrD: Boolean, errors: MutableList<String>) {
    checkSection(parent, "fcr_n", FCR_N_BUSINESS_ID, FCR_N_BUSINESS_ID in productTypes, hasFcrN, errors)
    checkSection(parent, "fcr_d", FCR_D_BUSINESS_ID, FCR_D_BUSINESS_ID in productTypes, hasFcrD, errors)
}

private fun checkSection(parent: String, section: String, productType: String, applied: Boolean, present: Boolean, errors: MutableList<String>) {
    if (applied && !present) errors += "$parent.$section is required for product type $productType"
    if (!applied && present) errors += "$parent.$section is not allowed without product type $productType"
}

/** Both directions of FCR-N are required, and are equal since the product is symmetric. */
private fun MutableList<String>.checkFcrN(section: String, field: String, up: BigDecimal, down: BigDecimal) {
    checkPower("$section.${field}_up", up)
    checkPower("$section.${field}_down", down)
    if (up.compareTo(down) != 0) add("$section.${field}_up and $section.${field}_down must be equal")
}

/** At least one direction of FCR-D is required. */
private fun MutableList<String>.checkFcrD(section: String, field: String, up: BigDecimal?, down: BigDecimal?) {
    if (up == null && down == null) add("$section must contain ${field}_up or ${field}_down")
    up?.let { checkPower("$section.${field}_up", it) }
    down?.let { checkPower("$section.${field}_down", it) }
}

private fun MutableList<String>.checkPower(path: String, value: BigDecimal) {
    if (value.signum() < 0) add("$path must be at least 0")
    if (value > MAXIMUM_POWER) add("$path must be at most $MAXIMUM_POWER")
    if (value.stripTrailingZeros().scale() > MAXIMUM_POWER_DECIMALS) add("$path must be a multiple of 0.001")
}
