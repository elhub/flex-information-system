package no.elhub.flex.api.serviceprovidinggroupproductapplication

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import kotlinx.serialization.json.JsonObject
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetails
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsMfrr
import no.elhub.flex.api.model.dto.generated.models.SpgpaApplicationDetailsMfrrRampingCapability
import java.math.BigDecimal

/*
 * The deprecated flat fields of an application are kept in sync with the mFRR application details, so that clients
 * that do not know the details still work. All of it can be removed together with the fields:
 * delete this file, and the calls to `applicationWithLegacy` and `legacyColumns` in the handler.
 */

/** The deprecated flat fields, with the type of their column. */
enum class LegacyField(val json: String, val cast: String) {
    MAXIMUM_ACTIVE_POWER_UP("maximum_active_power_up", "numeric"),
    MAXIMUM_ACTIVE_POWER_DOWN("maximum_active_power_down", "numeric"),
    RAMPING_CAPABILITY("ramping_capability", "text"),
    RAMPING_DESCRIPTION("ramping_description", "text"),
    ADDITIONAL_INFORMATION("additional_information", "text"),
}

/** The values of the deprecated flat fields. */
data class LegacyFields(
    val maximumActivePowerUp: BigDecimal? = null,
    val maximumActivePowerDown: BigDecimal? = null,
    val rampingCapability: String? = null,
    val rampingDescription: String? = null,
    val additionalInformation: String? = null,
) {
    operator fun get(field: LegacyField): Any? = when (field) {
        LegacyField.MAXIMUM_ACTIVE_POWER_UP -> maximumActivePowerUp
        LegacyField.MAXIMUM_ACTIVE_POWER_DOWN -> maximumActivePowerDown
        LegacyField.RAMPING_CAPABILITY -> rampingCapability
        LegacyField.RAMPING_DESCRIPTION -> rampingDescription
        LegacyField.ADDITIONAL_INFORMATION -> additionalInformation
    }

    /** These values, with the values of the [present] fields taken from [other]. */
    fun overlaid(other: LegacyFields, present: Set<LegacyField>) = LegacyFields(
        maximumActivePowerUp = if (LegacyField.MAXIMUM_ACTIVE_POWER_UP in present) other.maximumActivePowerUp else maximumActivePowerUp,
        maximumActivePowerDown = if (LegacyField.MAXIMUM_ACTIVE_POWER_DOWN in present) other.maximumActivePowerDown else maximumActivePowerDown,
        rampingCapability = if (LegacyField.RAMPING_CAPABILITY in present) other.rampingCapability else rampingCapability,
        rampingDescription = if (LegacyField.RAMPING_DESCRIPTION in present) other.rampingDescription else rampingDescription,
        additionalInformation = if (LegacyField.ADDITIONAL_INFORMATION in present) other.additionalInformation else additionalInformation,
    )

    companion object {
        val EMPTY = LegacyFields()

        fun of(details: SpgpaApplicationDetailsMfrr) = LegacyFields(
            maximumActivePowerUp = details.maximumActivePowerUp,
            maximumActivePowerDown = details.maximumActivePowerDown,
            rampingCapability = details.rampingCapability.value,
            rampingDescription = details.rampingDescription,
            additionalInformation = details.additionalInformation,
        )
    }
}

/** The deprecated flat fields of a request: their values, and which of them are in the request. */
data class LegacyRequest(val values: LegacyFields, val present: Set<LegacyField>) {
    /** The fields that are in the request with a value. */
    fun given(): List<LegacyField> = present.filter { values[it] != null }

    companion object {
        val NONE = LegacyRequest(LegacyFields.EMPTY, emptySet())

        fun of(body: JsonObject, values: LegacyFields) = LegacyRequest(values, LegacyField.entries.filter { it.json in body }.toSet())
    }
}

/**
 * The application details to write, given what the request says about the deprecated fields.
 *
 * - FCR has no deprecated fields: they must not be given.
 * - For mFRR, the details are built from the deprecated fields if the request has no details, and when they are both
 *   given they must agree. The details are also built for an application that has none yet.
 * - For the others the details are what the request says.
 */
fun applicationWithLegacy(
    variant: ProductVariant?,
    current: CurrentDetails,
    currentLegacy: LegacyFields,
    legacy: LegacyRequest,
    application: Field<SpgpaApplicationDetails?>,
): Either<List<String>, Field<SpgpaApplicationDetails?>> = when {
    variant == ProductVariant.FCR && legacy.given().isNotEmpty() ->
        listOf("${legacy.given().joinToString(", ") { it.json }} cannot be used for product types of kind ${variant.kind}, use application_details").left()

    variant != ProductVariant.MFRR -> application.right()

    application is Field.Value -> conflicts(application.value, legacy).let { if (it.isEmpty()) application.right() else it.left() }

    legacy.present.isNotEmpty() || current.application == null || current.variant != variant ->
        mfrrFromLegacy(currentLegacy.overlaid(legacy.values, legacy.present)).map { Field.Value(it) }

    else -> application.right()
}

/**
 * The deprecated fields to write, given the [application] details that are written.
 *
 * - For mFRR they are copied from the details.
 * - For FCR they are cleared, in case the application used to be for another variant.
 * - For the others they are what the request says.
 */
fun legacyColumns(
    variant: ProductVariant?,
    currentLegacy: LegacyFields,
    legacy: LegacyRequest,
    application: Field<SpgpaApplicationDetails?>,
): Map<LegacyField, Any?> = when (variant) {
    null -> legacy.present.associateWith { legacy.values[it] }

    ProductVariant.MFRR -> ((application as? Field.Value)?.value as? SpgpaApplicationDetailsMfrr)
        ?.let { LegacyFields.of(it) }
        ?.let { fields -> LegacyField.entries.associateWith { fields[it] } }
        .orEmpty()

    ProductVariant.FCR -> LegacyField.entries.filter { currentLegacy[it] != null }.associateWith { null }
}

private fun conflicts(details: SpgpaApplicationDetails?, legacy: LegacyRequest): List<String> {
    val fromDetails = (details as? SpgpaApplicationDetailsMfrr)?.let { LegacyFields.of(it) } ?: return emptyList()
    return legacy.present.filter { !sameValue(legacy.values[it], fromDetails[it]) }.map { "${it.json} conflicts with application_details.${it.json}" }
}

private fun sameValue(a: Any?, b: Any?): Boolean = if (a is BigDecimal && b is BigDecimal) a.compareTo(b) == 0 else a == b

private fun mfrrFromLegacy(legacy: LegacyFields): Either<List<String>, SpgpaApplicationDetailsMfrr> {
    val missing = LegacyField.entries.filter { it != LegacyField.ADDITIONAL_INFORMATION && legacy[it].let { value -> value == null || value == "" } }
    if (missing.isNotEmpty()) return missing.map { "${it.json} is required for product type $MFRR_BUSINESS_ID" }.left()

    val rampingCapability = SpgpaApplicationDetailsMfrrRampingCapability.fromValue(legacy.rampingCapability!!)
        ?: return listOf("ramping_capability must be one of: always, partial, never").left()

    return SpgpaApplicationDetailsMfrr(
        maximumActivePowerUp = legacy.maximumActivePowerUp!!,
        maximumActivePowerDown = legacy.maximumActivePowerDown!!,
        rampingCapability = rampingCapability,
        rampingDescription = legacy.rampingDescription!!,
        additionalInformation = legacy.additionalInformation,
    ).right()
}
